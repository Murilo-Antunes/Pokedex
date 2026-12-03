package com.naotendo.polkedex.domain.model

import java.util.Locale

fun pokemonArtworkUrl(id: Int): String =
    "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/$id.png"

fun formatPokemonId(id: Int): String = String.format(Locale.US, "#%03d", id)

/** Modelo leve usado nas listagens. */
data class Pokemon(
    val id: Int,
    val name: String,
    val types: List<PokemonType>,
) {
    val mainType: PokemonType get() = types.firstOrNull() ?: PokemonType.UNKNOWN
    val formattedId: String get() = formatPokemonId(id)
}

data class PokemonPage(
    val items: List<Pokemon>,
    val hasMore: Boolean,
)
