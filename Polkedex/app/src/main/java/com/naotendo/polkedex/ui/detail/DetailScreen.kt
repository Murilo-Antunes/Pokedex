package com.naotendo.polkedex.ui.detail

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Scale
import androidx.compose.material.icons.outlined.Straighten
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.naotendo.polkedex.domain.model.PokemonDetail
import com.naotendo.polkedex.domain.model.PokemonStat
import com.naotendo.polkedex.domain.model.formatPokemonId
import com.naotendo.polkedex.ui.components.ErrorState
import com.naotendo.polkedex.ui.components.PokemonImage
import com.naotendo.polkedex.ui.components.SpinningPokeball
import com.naotendo.polkedex.ui.components.TypeChip
import com.naotendo.polkedex.ui.theme.DividerColor
import com.naotendo.polkedex.ui.theme.InkDark
import com.naotendo.polkedex.ui.theme.InkMuted
import com.naotendo.polkedex.ui.theme.PokedexRed
import com.naotendo.polkedex.ui.theme.PokedexRedDark
import com.naotendo.polkedex.ui.theme.PokedexRedLight
import com.naotendo.polkedex.ui.theme.ScreenBackground
import com.naotendo.polkedex.ui.theme.color
import com.naotendo.polkedex.ui.theme.colorDark
import com.naotendo.polkedex.ui.theme.colorLight
import com.naotendo.polkedex.ui.theme.onColor
import kotlinx.coroutines.delay
import java.util.Locale

private const val MAX_BASE_STAT = 255f

@Composable
fun DetailScreen(
    viewModel: DetailViewModel,
    onBack: () -> Unit,
    onPokemonClick: (Int) -> Unit,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    AnimatedContent(
        targetState = state,
        transitionSpec = { fadeIn(tween(350)) togetherWith fadeOut(tween(200)) },
        contentKey = { it::class },
        label = "detailState",
    ) { current ->
        when (current) {
            DetailUiState.Loading -> DetailLoading(onBack)
            is DetailUiState.Error -> DetailError(current.message, onBack, viewModel::load)
            is DetailUiState.Success -> DetailContent(
                detail = current.detail,
                onBack = onBack,
                onPokemonClick = { id -> if (id != current.detail.speciesId) onPokemonClick(id) },
            )
        }
    }
}

// ───────────────────────────────────────────────────────── loading / erro

@Composable
private fun DetailLoading(onBack: () -> Unit) {
    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(PokedexRedLight, PokedexRed, PokedexRedDark)))
    ) {
        SpinningPokeball(Modifier.size(96.dp).align(Alignment.Center), Color.White, durationMillis = 1_100)
        BackButton(onBack, Color.White, Modifier.align(Alignment.TopStart).statusBarsPadding().padding(8.dp))
    }
}

@Composable
private fun DetailError(message: String, onBack: () -> Unit, onRetry: () -> Unit) {
    Box(Modifier.fillMaxSize().background(ScreenBackground)) {
        ErrorState(message, onRetry)
        BackButton(onBack, InkDark, Modifier.align(Alignment.TopStart).statusBarsPadding().padding(8.dp))
    }
}

@Composable
private fun BackButton(onBack: () -> Unit, tint: Color, modifier: Modifier = Modifier) {
    IconButton(onClick = onBack, modifier = modifier) {
        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = tint, modifier = Modifier.size(28.dp))
    }
}

// ───────────────────────────────────────────────────────────── conteúdo

@Composable
private fun DetailContent(
    detail: PokemonDetail,
    onBack: () -> Unit,
    onPokemonClick: (Int) -> Unit,
) {
    val type = detail.mainType
    val accent = type.color
    val accentDark = type.colorDark
    val scroll = rememberScrollState()

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(type.colorLight, accent, accentDark)))
    ) {
        // Pokébola gigante girando lentamente atrás do herói
        SpinningPokeball(
            modifier = Modifier.size(340.dp).align(Alignment.TopEnd).offset(x = 120.dp, y = 30.dp),
            color = Color.White.copy(alpha = 0.16f),
            durationMillis = 45_000,
        )

        Column(Modifier.fillMaxSize().verticalScroll(scroll)) {
            Spacer(Modifier.statusBarsPadding().height(64.dp))
            Box(Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth()) {
                    Spacer(Modifier.height(176.dp))
                    DetailSheet(detail, accent, accentDark, onPokemonClick)
                }
                HeroImage(detail, Modifier.align(Alignment.TopCenter))
            }
        }

        DetailHeader(
            name = detail.name,
            id = detail.id,
            color = accent,
            contentColor = type.onColor,
            scroll = scroll,
            onBack = onBack,
            modifier = Modifier.align(Alignment.TopCenter),
        )
    }
}

@Composable
private fun DetailHeader(
    name: String,
    id: Int,
    color: Color,
    contentColor: Color,
    scroll: ScrollState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier
            .fillMaxWidth()
            // o cabeçalho ganha cor sólida conforme a página rola
            .drawBehind { drawRect(color.copy(alpha = (scroll.value / 260f).coerceIn(0f, 1f))) }
            .statusBarsPadding()
            .padding(horizontal = 8.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BackButton(onBack, contentColor)
        Text(
            text = name,
            color = contentColor,
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(start = 4.dp),
        )
        Text(
            text = formatPokemonId(id),
            color = contentColor.copy(alpha = 0.9f),
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(end = 12.dp),
        )
    }
}

@Composable
private fun HeroImage(detail: PokemonDetail, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "float")
    val floatY by transition.animateFloat(
        initialValue = 0f,
        targetValue = -12f,
        animationSpec = infiniteRepeatable(tween(2200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "floatY",
    )
    val appear = remember { Animatable(0.6f) }
    LaunchedEffect(Unit) {
        appear.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow))
    }
    PokemonImage(
        id = detail.id,
        contentDescription = detail.name,
        modifier = modifier
            .size(246.dp)
            .graphicsLayer {
                translationY = floatY.dp.toPx()
                scaleX = appear.value
                scaleY = appear.value
            },
    )
}

@Composable
private fun DetailSheet(
    detail: PokemonDetail,
    accent: Color,
    accentDark: Color,
    onPokemonClick: (Int) -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 600.dp)
            .clip(RoundedCornerShape(topStart = 38.dp, topEnd = 38.dp))
            .background(Color.White)
            .padding(horizontal = 24.dp)
            .padding(top = 84.dp, bottom = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            detail.types.forEach { TypeChip(it, large = true) }
        }

        Spacer(Modifier.height(24.dp))
        SectionTitle("About", accentDark)
        Spacer(Modifier.height(16.dp))
        AboutRow(detail, accent)
        if (detail.description.isNotBlank()) {
            Spacer(Modifier.height(18.dp))
            Text(
                text = detail.description,
                color = InkDark.copy(alpha = 0.85f),
                fontSize = 14.sp,
                lineHeight = 22.sp,
                textAlign = TextAlign.Justify,
            )
        }

        Spacer(Modifier.height(28.dp))
        SectionTitle("Base Stats", accentDark)
        Spacer(Modifier.height(14.dp))
        detail.stats.forEachIndexed { index, stat ->
            StatRow(stat, accent, accentDark, index)
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = "Total ${detail.totalStats}",
            color = InkMuted,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.align(Alignment.End),
        )

        Spacer(Modifier.height(28.dp))
        SectionTitle("Evolutions", accentDark)
        Spacer(Modifier.height(14.dp))
        EvolutionSection(
            chain = detail.evolutionChain,
            currentSpeciesId = detail.speciesId,
            accent = accent,
            accentDark = accentDark,
            onPokemonClick = onPokemonClick,
        )

        Spacer(Modifier.navigationBarsPadding())
    }
}

@Composable
private fun SectionTitle(text: String, color: Color) {
    Text(text = text, color = color, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
}

// ─────────────────────────────────────────────────────────────── About

@Composable
private fun AboutRow(detail: PokemonDetail, accent: Color) {
    Row(
        Modifier.fillMaxWidth().height(IntrinsicSize.Min),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AboutItem(Modifier.weight(1f), Icons.Outlined.Scale, listOf("${decimal(detail.weightKg)} kg"), "Weight", accent)
        VerticalSeparator()
        AboutItem(Modifier.weight(1f), Icons.Outlined.Straighten, listOf("${decimal(detail.heightMeters)} m"), "Height", accent)
        VerticalSeparator()
        AboutItem(
            Modifier.weight(1.25f),
            Icons.Outlined.AutoAwesome,
            detail.abilities.take(3).ifEmpty { listOf("—") },
            "Abilities",
            accent,
        )
    }
}

private fun decimal(value: Double): String = String.format(Locale.getDefault(), "%.1f", value)

@Composable
private fun AboutItem(
    modifier: Modifier,
    icon: ImageVector,
    values: List<String>,
    caption: String,
    accent: Color,
) {
    Column(modifier.padding(horizontal = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(6.dp))
            Column {
                values.forEach {
                    Text(text = it, color = InkDark, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(text = caption, color = InkMuted, fontSize = 11.sp)
    }
}

@Composable
private fun VerticalSeparator() {
    Box(Modifier.width(1.dp).fillMaxHeight().background(DividerColor))
}

// ─────────────────────────────────────────────────────────────── Stats

@Composable
private fun StatRow(stat: PokemonStat, accent: Color, accentDark: Color, index: Int) {
    var target by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(stat) {
        delay(250L + index * 90L)
        target = (stat.value / MAX_BASE_STAT).coerceIn(0f, 1f)
    }
    val progress by animateFloatAsState(
        targetValue = target,
        animationSpec = tween(900, easing = FastOutSlowInEasing),
        label = "stat",
    )

    Row(
        Modifier.fillMaxWidth().padding(vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stat.kind.abbreviation,
            color = accentDark,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            textAlign = TextAlign.End,
            modifier = Modifier.width(44.dp),
        )
        Box(Modifier.padding(horizontal = 10.dp).width(1.dp).height(14.dp).background(DividerColor))
        Text(
            text = stat.value.toString().padStart(3, '0'),
            color = InkDark,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.width(30.dp),
        )
        Box(
            Modifier
                .weight(1f)
                .height(9.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.16f))
        ) {
            Box(
                Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(progress)
                    .clip(CircleShape)
                    .background(Brush.horizontalGradient(listOf(accent.copy(alpha = 0.7f), accent)))
            )
        }
    }
}
