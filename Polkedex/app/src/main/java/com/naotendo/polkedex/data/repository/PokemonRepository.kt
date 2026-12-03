package com.naotendo.polkedex.data.repository

import com.naotendo.polkedex.data.mapper.toDetail
import com.naotendo.polkedex.data.mapper.toEvolutionChain
import com.naotendo.polkedex.data.mapper.toSummary
import com.naotendo.polkedex.data.remote.PokeApiService
import com.naotendo.polkedex.data.remote.dto.NamedResourceDto
import com.naotendo.polkedex.domain.model.Pokemon
import com.naotendo.polkedex.domain.model.PokemonDetail
import com.naotendo.polkedex.domain.model.PokemonPage
import com.naotendo.polkedex.util.extractResourceId
import com.naotendo.polkedex.util.safeApiCall
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import retrofit2.HttpException

class PokemonRepository(private val api: PokeApiService) {

    private val pokemonSummaryCache = ConcurrentHashMap<String, Pokemon>()
    private val pokemonDetailCache = ConcurrentHashMap<Int, PokemonDetail>()
    private var allPokemonNames: List<NamedResourceDto>? = null
    private val nameIndexLock = Mutex()

    /** Lista paginada. Cada item é enriquecido (tipos) com chamadas paralelas. */
    suspend fun getPokemonPage(offset: Int, limit: Int = PAGE_SIZE): Result<PokemonPage> =
        safeApiCall {
            val response = api.getPokemonPage(limit = limit, offset = offset)
            // IDs >= 10000 são formas alternativas (mega, gmax...). Mantemos só a Pokédex "clássica".
            val filteredResults = response.results.filter { it.url.extractResourceId() < FORM_ID_START }
            val items = fetchSummaries(filteredResults.map { it.name })
            PokemonPage(
                items = items,
                hasMore = filteredResults.size == response.results.size && offset + response.results.size < response.count,
            )
        }

    /** Busca por nome (parcial) ou por ID. */
    suspend fun search(query: String): Result<List<Pokemon>> = safeApiCall {
        val sanitizedQuery = query.trim().lowercase().removePrefix("#").replace(' ', '-')
        if (sanitizedQuery.isEmpty()) return@safeApiCall emptyList<Pokemon>()

        val id = sanitizedQuery.toIntOrNull()
        if (id != null) {
            listOfNotNull(fetchByIdOrNull(id))
        } else {
            val matches = loadNameIndex()
                .filter { it.name.contains(sanitizedQuery) }
                .sortedWith(
                    compareBy<NamedResourceDto>({ !it.name.startsWith(sanitizedQuery) }, { it.url.extractResourceId() })
                )
                .take(MAX_SEARCH_RESULTS)
            fetchSummaries(matches.map { it.name })
        }
    }

    /** Detalhes + espécie (descrição) + cadeia evolutiva. */
    suspend fun getPokemonDetail(id: Int): Result<PokemonDetail> = safeApiCall {
        pokemonDetailCache[id]?.let { return@safeApiCall it }

        val dto = api.getPokemon(id.toString())
        // Espécie e evolução são "best effort": se falharem, a tela continua funcionando.
        val species = safeApiCall { api.getSpecies(dto.species.url) }.getOrNull()
        val chain = species?.evolutionChain?.url?.let { url ->
            safeApiCall { api.getEvolutionChain(url).chain.toEvolutionChain() }.getOrNull()
        }
        dto.toDetail(species, chain).also { pokemonDetailCache[id] = it }
    }

    // ---------------------------------------------------------------- helpers

    private suspend fun fetchSummaries(names: List<String>): List<Pokemon> = coroutineScope {
        names.map { name ->
            async {
                pokemonSummaryCache[name]
                    ?: api.getPokemon(name).toSummary().also { pokemonSummaryCache[name] = it }
            }
        }.awaitAll()
    }

    private suspend fun fetchByIdOrNull(id: Int): Pokemon? =
        try {
            api.getPokemon(id.toString()).toSummary().also { pokemonSummaryCache[it.name] = it }
        } catch (e: HttpException) {
            if (e.code() == 404) null else throw e
        }

    private suspend fun loadNameIndex(): List<NamedResourceDto> = nameIndexLock.withLock {
        allPokemonNames ?: api.getPokemonPage(limit = INDEX_LIMIT, offset = 0).results
            .filter { it.url.extractResourceId() < FORM_ID_START }
            .also { allPokemonNames = it }
    }

    companion object {
        const val PAGE_SIZE = 24
        private const val MAX_SEARCH_RESULTS = 30
        private const val INDEX_LIMIT = 2000
        private const val FORM_ID_START = 10_000
    }
}
