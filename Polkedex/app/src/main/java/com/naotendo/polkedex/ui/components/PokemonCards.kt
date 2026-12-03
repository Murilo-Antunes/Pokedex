package com.naotendo.polkedex.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.naotendo.polkedex.domain.model.Pokemon
import com.naotendo.polkedex.ui.theme.InkDark
import com.naotendo.polkedex.ui.theme.color
import com.naotendo.polkedex.ui.theme.colorDark
import com.naotendo.polkedex.ui.theme.onColor

/** Card do modo GRADE: fundo com leve degradê do tipo, pokébola de marca d'água e faixa com o nome. */
@Composable
fun PokemonGridCard(pokemon: Pokemon, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val type = pokemon.mainType
    val color = type.color
    val shape = RoundedCornerShape(22.dp)

    Box(
        modifier
            .appearAnimation()
            .bouncyClickable(shape, onClick)
            .background(Brush.verticalGradient(listOf(color.copy(alpha = 0.18f), Color.White)))
            .border(1.5.dp, color.copy(alpha = 0.6f), shape)
    ) {
        PokeballMark(
            Modifier.size(104.dp).align(Alignment.Center).offset(y = (-14).dp),
            color.copy(alpha = 0.13f),
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = pokemon.formattedId,
                color = type.colorDark,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                modifier = Modifier.align(Alignment.End).padding(top = 8.dp, end = 10.dp),
            )
            PokemonImage(pokemon.id, Modifier.size(88.dp), pokemon.name)
            Box(
                Modifier.fillMaxWidth().background(color).padding(vertical = 7.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = pokemon.name,
                    color = type.onColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** Card do modo LISTA: arte grande, número, nome e chips de tipo. */
@Composable
fun PokemonListCard(pokemon: Pokemon, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val type = pokemon.mainType
    val color = type.color
    val shape = RoundedCornerShape(26.dp)

    Box(
        modifier
            .fillMaxWidth()
            .appearAnimation()
            .bouncyClickable(shape, onClick)
            .background(Brush.horizontalGradient(listOf(color.copy(alpha = 0.22f), Color.White)))
            .border(1.5.dp, color.copy(alpha = 0.6f), shape)
    ) {
        PokeballMark(
            Modifier.size(150.dp).align(Alignment.CenterEnd).offset(x = 44.dp),
            color.copy(alpha = 0.12f),
        )
        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(96.dp).clip(CircleShape).background(color.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                PokemonImage(pokemon.id, Modifier.size(88.dp), pokemon.name)
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = pokemon.formattedId,
                    color = type.colorDark,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                )
                Text(
                    text = pokemon.name,
                    color = InkDark,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    pokemon.types.forEach { TypeChip(it) }
                }
            }
            Icon(
                Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = type.colorDark,
                modifier = Modifier.padding(end = 6.dp).size(22.dp),
            )
        }
    }
}
