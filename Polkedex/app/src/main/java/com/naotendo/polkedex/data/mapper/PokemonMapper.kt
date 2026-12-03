package com.naotendo.polkedex.data.mapper

import com.naotendo.polkedex.data.remote.dto.ChainLinkDto
import com.naotendo.polkedex.data.remote.dto.EvolutionDetailDto
import com.naotendo.polkedex.data.remote.dto.PokemonDto
import com.naotendo.polkedex.data.remote.dto.SpeciesDto
import com.naotendo.polkedex.domain.model.EvolutionChain
import com.naotendo.polkedex.domain.model.EvolutionNode
import com.naotendo.polkedex.domain.model.Pokemon
import com.naotendo.polkedex.domain.model.PokemonDetail
import com.naotendo.polkedex.domain.model.PokemonStat
import com.naotendo.polkedex.domain.model.PokemonType
import com.naotendo.polkedex.domain.model.StatKind
import com.naotendo.polkedex.util.extractResourceId
import com.naotendo.polkedex.util.toDisplayName

fun PokemonDto.toSummary(): Pokemon = Pokemon(
    id = id,
    name = name.toDisplayName(),
    types = types.sortedBy { it.slot }.map { PokemonType.fromApiName(it.type.name) },
)

fun PokemonDto.toDetail(speciesDto: SpeciesDto?, chain: EvolutionChain?): PokemonDetail {
    val pokemonSummary = toSummary()
    return PokemonDetail(
        id = id,
        speciesId = species.url.extractResourceId(),
        name = pokemonSummary.name,
        types = pokemonSummary.types.ifEmpty { listOf(PokemonType.UNKNOWN) },
        heightMeters = height / 10.0,
        weightKg = weight / 10.0,
        abilities = abilities.sortedBy { it.isHidden }.map { it.ability.name.toDisplayName() },
        description = speciesDto?.englishDescription().orEmpty(),
        stats = stats.mapNotNull { statSlot ->
            StatKind.fromApiName(statSlot.stat.name)?.let { PokemonStat(it, statSlot.baseStat) }
        },
        evolutionChain = chain ?: EvolutionChain.single(EvolutionNode(id, pokemonSummary.name, null)),
    )
}

private fun SpeciesDto.englishDescription(): String =
    flavorTextEntries
        .firstOrNull { it.language.name == "en" }
        ?.flavorText
        ?.replace('\n', ' ')
        ?.replace('\u000c', ' ')
        ?.replace(Regex("\\s+"), " ")
        ?.trim()
        .orEmpty()

/** Percorre a árvore da PokéAPI nível a nível (BFS) gerando os estágios. */
fun ChainLinkDto.toEvolutionChain(): EvolutionChain {
    val evolutionStages = mutableListOf<List<EvolutionNode>>()
    var currentLevel = listOf(this)
    while (currentLevel.isNotEmpty()) {
        evolutionStages += currentLevel.map { it.toNode() }
        currentLevel = currentLevel.flatMap { it.evolvesTo }
    }
    return EvolutionChain(evolutionStages)
}

private fun ChainLinkDto.toNode() = EvolutionNode(
    id = species.url.extractResourceId(),
    name = species.name.toDisplayName(),
    condition = evolutionDetails.firstOrNull()?.describe(),
)

private fun EvolutionDetailDto.describe(): String? = when {
    minLevel != null -> "Lv. $minLevel"
    item != null -> item.name.toDisplayName()
    minHappiness != null -> "Friendship"
    trigger?.name == "trade" -> "Trade"
    else -> trigger?.name?.toDisplayName()
}
