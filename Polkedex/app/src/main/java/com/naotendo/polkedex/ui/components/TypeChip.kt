package com.naotendo.polkedex.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.naotendo.polkedex.domain.model.PokemonType
import com.naotendo.polkedex.ui.theme.color
import com.naotendo.polkedex.ui.theme.onColor

@Composable
fun TypeChip(type: PokemonType, modifier: Modifier = Modifier, large: Boolean = false) {
    Box(
        modifier
            .clip(CircleShape)
            .background(type.color)
            .padding(horizontal = if (large) 20.dp else 12.dp, vertical = if (large) 7.dp else 4.dp)
    ) {
        Text(
            text = type.displayName,
            color = type.onColor,
            fontWeight = FontWeight.ExtraBold,
            fontSize = if (large) 14.sp else 12.sp,
        )
    }
}
