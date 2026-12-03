package com.naotendo.polkedex.data.remote

import com.naotendo.polkedex.data.remote.dto.EvolutionChainDto
import com.naotendo.polkedex.data.remote.dto.PokemonDto
import com.naotendo.polkedex.data.remote.dto.PokemonListResponseDto
import com.naotendo.polkedex.data.remote.dto.SpeciesDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Url

interface PokeApiService {

    @GET("pokemon")
    suspend fun getPokemonPage(
        @Query("limit") limit: Int,
        @Query("offset") offset: Int,
    ): PokemonListResponseDto

    /** Aceita nome ("pikachu") ou ID ("25"). */
    @GET("pokemon/{nameOrId}")
    suspend fun getPokemon(@Path("nameOrId") nameOrId: String): PokemonDto

    @GET
    suspend fun getSpecies(@Url url: String): SpeciesDto

    @GET
    suspend fun getEvolutionChain(@Url url: String): EvolutionChainDto
}
