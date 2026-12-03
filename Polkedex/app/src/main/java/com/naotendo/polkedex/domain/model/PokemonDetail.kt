package com.naotendo.polkedex.domain.model

enum class StatKind(val apiName: String, val abbreviation: String) {
    HP("hp", "HP"),
    ATTACK("attack", "ATK"),
    DEFENSE("defense", "DEF"),
    SPECIAL_ATTACK("special-attack", "SATK"),
    SPECIAL_DEFENSE("special-defense", "SDEF"),
    SPEED("speed", "SPD");

    companion object {
        fun fromApiName(name: String): StatKind? = entries.firstOrNull { it.apiName == name }
    }
}

data class PokemonStat(val kind: StatKind, val value: Int)

/** DESAFIO 2 — um pokémon dentro da cadeia evolutiva. */
data class EvolutionNode(
    val id: Int,
    val name: String,
    /** Como chega nesta forma: "Lv. 16", "Fire Stone", "Trade"… (null para o estágio base). */
    val condition: String?,
)

/**
 * Cadeia evolutiva organizada em estágios.
 * Ex.: Eevee -> [[Eevee], [Vaporeon, Jolteon, Flareon, ...]]
 * Estágios anteriores ao atual = involuções; posteriores = evoluções.
 */
data class EvolutionChain(val stages: List<List<EvolutionNode>>) {
    val hasEvolutions: Boolean get() = stages.size > 1

    companion object {
        fun single(node: EvolutionNode) = EvolutionChain(listOf(listOf(node)))
    }
}

data class PokemonDetail(
    val id: Int,
    val speciesId: Int,
    val name: String,
    val types: List<PokemonType>,
    val heightMeters: Double,
    val weightKg: Double,
    val abilities: List<String>,
    val description: String,
    val stats: List<PokemonStat>,
    val evolutionChain: EvolutionChain,
) {
    val mainType: PokemonType get() = types.firstOrNull() ?: PokemonType.UNKNOWN
    val formattedId: String get() = formatPokemonId(id)
    val totalStats: Int get() = stats.sumOf { it.value }
}
