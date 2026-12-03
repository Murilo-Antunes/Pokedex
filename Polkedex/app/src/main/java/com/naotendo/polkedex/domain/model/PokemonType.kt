package com.naotendo.polkedex.domain.model

/**
 * DESAFIO 1 — cores organizadas por tipo usando ENUM com construtor.
 * O domínio guarda só o valor ARGB (Long); a camada de UI converte para Color.
 */
enum class PokemonType(val apiName: String, val colorHex: Long) {
    NORMAL("normal", 0xFFA8A77A),
    FIRE("fire", 0xFFEE8130),
    WATER("water", 0xFF6390F0),
    ELECTRIC("electric", 0xFFF7D02C),
    GRASS("grass", 0xFF7AC74C),
    ICE("ice", 0xFF96D9D6),
    FIGHTING("fighting", 0xFFC22E28),
    POISON("poison", 0xFFA33EA1),
    GROUND("ground", 0xFFE2BF65),
    FLYING("flying", 0xFFA98FF3),
    PSYCHIC("psychic", 0xFFF95587),
    BUG("bug", 0xFFA6B91A),
    ROCK("rock", 0xFFB6A136),
    GHOST("ghost", 0xFF735797),
    DRAGON("dragon", 0xFF6F35FC),
    DARK("dark", 0xFF705746),
    STEEL("steel", 0xFFB7B7CE),
    FAIRY("fairy", 0xFFD685AD),
    UNKNOWN("unknown", 0xFF68A090);

    val displayName: String get() = name.lowercase().replaceFirstChar { it.uppercase() }

    companion object {
        fun fromApiName(name: String): PokemonType =
            entries.firstOrNull { it.apiName == name } ?: UNKNOWN
    }
}
