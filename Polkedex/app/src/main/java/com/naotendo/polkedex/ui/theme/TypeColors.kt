package com.naotendo.polkedex.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import com.naotendo.polkedex.domain.model.PokemonType

/** Ponte domínio -> UI: transforma o ARGB do enum em paleta Compose. */
val PokemonType.color: Color get() = Color(colorHex)
val PokemonType.colorDark: Color get() = lerp(color, Color.Black, 0.28f)
val PokemonType.colorLight: Color get() = lerp(color, Color.White, 0.22f)

/** Cor de texto/ícone legível sobre a cor do tipo (escuro em amarelos/gelo, branco no resto). */
val PokemonType.onColor: Color
    get() = if (color.luminance() > 0.55f) Color(0xFF2B2B35) else Color.White
