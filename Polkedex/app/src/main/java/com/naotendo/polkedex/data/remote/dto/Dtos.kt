package com.naotendo.polkedex.data.remote.dto

import com.google.gson.annotations.SerializedName

data class NamedResourceDto(val name: String, val url: String)
data class UrlResourceDto(val url: String)

data class PokemonListResponseDto(val count: Int, val results: List<NamedResourceDto>)

data class PokemonDto(
    val id: Int,
    val name: String,
    val height: Int,   // decímetros
    val weight: Int,   // hectogramas
    val species: NamedResourceDto,
    val types: List<TypeSlotDto>,
    val stats: List<StatSlotDto>,
    val abilities: List<AbilitySlotDto>,
)

data class TypeSlotDto(val slot: Int, val type: NamedResourceDto)
data class StatSlotDto(@SerializedName("base_stat") val baseStat: Int, val stat: NamedResourceDto)
data class AbilitySlotDto(
    val ability: NamedResourceDto,
    @SerializedName("is_hidden") val isHidden: Boolean,
)

data class SpeciesDto(
    @SerializedName("flavor_text_entries") val flavorTextEntries: List<FlavorTextDto>,
    @SerializedName("evolution_chain") val evolutionChain: UrlResourceDto?,
)

data class FlavorTextDto(
    @SerializedName("flavor_text") val flavorText: String,
    val language: NamedResourceDto,
)

data class EvolutionChainDto(val chain: ChainLinkDto)

data class ChainLinkDto(
    val species: NamedResourceDto,
    @SerializedName("evolution_details") val evolutionDetails: List<EvolutionDetailDto>,
    @SerializedName("evolves_to") val evolvesTo: List<ChainLinkDto>,
)

data class EvolutionDetailDto(
    @SerializedName("min_level") val minLevel: Int?,
    @SerializedName("min_happiness") val minHappiness: Int?,
    val item: NamedResourceDto?,
    val trigger: NamedResourceDto?,
)
