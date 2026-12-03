package com.naotendo.polkedex.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.naotendo.polkedex.domain.model.EvolutionChain
import com.naotendo.polkedex.domain.model.EvolutionNode
import com.naotendo.polkedex.domain.model.formatPokemonId
import com.naotendo.polkedex.ui.components.PokemonImage
import com.naotendo.polkedex.ui.components.bouncyClickable
import com.naotendo.polkedex.ui.theme.InkDark
import com.naotendo.polkedex.ui.theme.InkMuted

/**
 * DESAFIO 2 — evoluções e involuções.
 * Estágios à esquerda do pokémon atual são involuções; à direita, evoluções.
 * Ramificações (ex.: Eevee) aparecem empilhadas no mesmo estágio.
 */
@Composable
fun EvolutionSection(
    chain: EvolutionChain,
    currentSpeciesId: Int,
    accent: Color,
    accentDark: Color,
    onPokemonClick: (Int) -> Unit,
) {
    if (!chain.hasEvolutions) {
        Text("This Pokémon doesn’t evolve.", color = InkMuted, fontSize = 14.sp)
        return
    }
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        val minWidth = maxWidth
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()).widthIn(min = minWidth),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            chain.stages.forEachIndexed { index, stage ->
                if (index > 0) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.padding(horizontal = 6.dp).size(22.dp),
                    )
                }
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    stage.forEach { node ->
                        EvolutionItem(
                            node = node,
                            isCurrent = node.id == currentSpeciesId,
                            accent = accent,
                            accentDark = accentDark,
                            onClick = { onPokemonClick(node.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EvolutionItem(
    node: EvolutionNode,
    isCurrent: Boolean,
    accent: Color,
    accentDark: Color,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = Modifier
            .width(94.dp)
            .bouncyClickable(shape, onClick)
            .background(if (isCurrent) accent.copy(alpha = 0.14f) else Color.Transparent)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .size(78.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.12f))
                .border(if (isCurrent) 2.5.dp else 0.dp, accent, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            PokemonImage(node.id, Modifier.size(68.dp), node.name)
        }
        Text(
            text = node.name,
            color = InkDark,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 6.dp),
        )
        Text(
            text = formatPokemonId(node.id),
            color = accentDark,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
        )
        if (node.condition != null) {
            Text(
                text = node.condition,
                color = InkMuted,
                fontSize = 10.sp,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
