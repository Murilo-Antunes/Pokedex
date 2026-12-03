package com.naotendo.polkedex.ui.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.naotendo.polkedex.domain.model.Pokemon
import com.naotendo.polkedex.ui.components.EmptyState
import com.naotendo.polkedex.ui.components.ErrorState
import com.naotendo.polkedex.ui.components.PokeballMark
import com.naotendo.polkedex.ui.components.PokemonGridCard
import com.naotendo.polkedex.ui.components.PokemonListCard
import com.naotendo.polkedex.ui.components.SpinningPokeball
import com.naotendo.polkedex.ui.components.shimmer
import com.naotendo.polkedex.ui.theme.InkDark
import com.naotendo.polkedex.ui.theme.InkMuted
import com.naotendo.polkedex.ui.theme.PokedexRed
import com.naotendo.polkedex.ui.theme.PokedexRedDark
import com.naotendo.polkedex.ui.theme.PokedexRedLight
import com.naotendo.polkedex.ui.theme.ScreenBackground

private val HeaderShape = RoundedCornerShape(bottomStart = 34.dp, bottomEnd = 34.dp)
private val GridMinCell = 108.dp

@Composable
fun HomeScreen(viewModel: HomeViewModel, onPokemonClick: (Int) -> Unit) {
    val homeUiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(Modifier.fillMaxSize().background(ScreenBackground)) {
        HomeHeader(
            query = homeUiState.query,
            onQueryChange = viewModel::onQueryChange,
            layout = homeUiState.layout,
            onToggleLayout = viewModel::toggleLayout,
        )
        Box(Modifier.weight(1f).fillMaxWidth()) {
            HomeContent(
                state = homeUiState,
                onPokemonClick = onPokemonClick,
                onLoadMore = viewModel::loadNextPage,
                onRetry = viewModel::retry,
                onRetrySearch = viewModel::retrySearch,
            )
            if (homeUiState.isSearching && homeUiState.searchResults != null) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
                    color = PokedexRed,
                    trackColor = Color.Transparent,
                )
            }
        }
    }
}

// ───────────────────────────────────────────────────────────── cabeçalho

@Composable
private fun HomeHeader(
    query: String,
    onQueryChange: (String) -> Unit,
    layout: ListLayout,
    onToggleLayout: () -> Unit,
) {
    Box(
        Modifier
            .fillMaxWidth()
            .shadow(10.dp, HeaderShape)
            .background(Brush.verticalGradient(listOf(PokedexRedLight, PokedexRed, PokedexRedDark)))
    ) {
        SpinningPokeball(
            modifier = Modifier.size(230.dp).align(Alignment.TopEnd).offset(x = 80.dp, y = (-56).dp),
            color = Color.White.copy(alpha = 0.14f),
            durationMillis = 40_000,
        )
        Column(
            Modifier.statusBarsPadding().padding(horizontal = 20.dp).padding(top = 12.dp, bottom = 24.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                PokeballMark(Modifier.size(40.dp), Color.White)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        text = "Pokédex",
                        color = Color.White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.5).sp,
                    )
                    Text(
                        text = "Gotta catch ’em all",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 13.sp,
                    )
                }
                LayoutToggle(layout, onToggleLayout)
            }
            Spacer(Modifier.height(18.dp))
            SearchField(query, onQueryChange)
        }
    }
}

@Composable
private fun LayoutToggle(layout: ListLayout, onToggle: () -> Unit) {
    Box(
        Modifier.size(46.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.2f)).clickable(onClick = onToggle),
        contentAlignment = Alignment.Center,
    ) {
        AnimatedContent(
            targetState = layout,
            transitionSpec = { (scaleIn() + fadeIn()) togetherWith (scaleOut() + fadeOut()) },
            label = "layoutToggle",
        ) { current ->
            Icon(
                imageVector = if (current == ListLayout.GRID) Icons.Rounded.ViewAgenda else Icons.Rounded.GridView,
                contentDescription = "Switch layout",
                tint = Color.White,
                modifier = Modifier.size(24.dp),
            )
        }
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    val focusManager = LocalFocusManager.current
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth().shadow(8.dp, CircleShape),
        placeholder = { Text("Nome ou ID", color = InkMuted) },
        trailingIcon = {
            if (query.isEmpty()) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = InkMuted)
            } else {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = InkMuted)
                }
            }
        },
        singleLine = true,
        shape = CircleShape,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
        colors = TextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            cursorColor = PokedexRed,
            focusedTextColor = InkDark,
            unfocusedTextColor = InkDark,
        ),
    )
}

// ───────────────────────────────────────────────────────────── conteúdo

private data class Footer(val loading: Boolean, val error: String?, val end: Boolean) {
    val visible: Boolean get() = loading || error != null || end
}

@Composable
private fun HomeContent(
    state: HomeUiState,
    onPokemonClick: (Int) -> Unit,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit,
    onRetrySearch: () -> Unit,
) {
    val searchResults = state.searchResults
    val searchError = state.searchError
    val pageError = state.error

    when {
        state.isSearchActive -> when {
            searchResults.isNullOrEmpty() && searchError != null -> ErrorState(searchError, onRetrySearch)
            searchResults == null -> CollectionSkeleton(state.layout)
            searchResults.isEmpty() -> EmptyState(
                title = "No Pokémon found",
                subtitle = "Nothing matches “${state.query.trim()}”.\nTry another name or an ID like 25.",
            )
            else -> PokemonCollection(
                items = searchResults,
                label = if (searchResults.size == 1) "1 result" else "${searchResults.size} results",
                layout = state.layout,
                footer = Footer(loading = false, error = null, end = false),
                onPokemonClick = onPokemonClick,
                onLoadMore = {},
                onRetry = {},
            )
        }
        state.pokemons.isEmpty() ->
            if (pageError != null) ErrorState(pageError, onRetry) else CollectionSkeleton(state.layout)
        else -> PokemonCollection(
            items = state.pokemons,
            label = "All Pokémon",
            layout = state.layout,
            footer = Footer(state.isLoadingPage, pageError, state.endReached),
            onPokemonClick = onPokemonClick,
            onLoadMore = onLoadMore,
            onRetry = onRetry,
        )
    }
}

@Composable
private fun PokemonCollection(
    items: List<Pokemon>,
    label: String,
    layout: ListLayout,
    footer: Footer,
    onPokemonClick: (Int) -> Unit,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit,
) {
    Crossfade(targetState = layout, label = "layoutCrossfade") { currentLayout ->
        when (currentLayout) {
            ListLayout.GRID -> PokemonGrid(items, label, footer, onPokemonClick, onLoadMore, onRetry)
            ListLayout.LIST -> PokemonList(items, label, footer, onPokemonClick, onLoadMore, onRetry)
        }
    }
}

@Composable
private fun contentPadding(): PaddingValues {
    val bottomPadding = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    return PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = bottomPadding + 24.dp)
}

@Composable
private fun PokemonGrid(
    items: List<Pokemon>,
    label: String,
    footer: Footer,
    onPokemonClick: (Int) -> Unit,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit,
) {
    val gridState = rememberLazyGridState()
    val isNearEnd by remember {
        derivedStateOf {
            val layoutInfo = gridState.layoutInfo
            val lastVisibleItem = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            layoutInfo.totalItemsCount > 0 && lastVisibleItem >= layoutInfo.totalItemsCount - 6
        }
    }
    LaunchedEffect(isNearEnd, items.size) { if (isNearEnd) onLoadMore() }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(GridMinCell),
        state = gridState,
        contentPadding = contentPadding(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) { SectionLabel(label) }
        items(items, key = { it.id }) { pokemon ->
            PokemonGridCard(pokemon, onClick = { onPokemonClick(pokemon.id) })
        }
        if (footer.visible) {
            item(span = { GridItemSpan(maxLineSpan) }) { ListFooter(footer, onRetry) }
        }
    }
}

@Composable
private fun PokemonList(
    items: List<Pokemon>,
    label: String,
    footer: Footer,
    onPokemonClick: (Int) -> Unit,
    onLoadMore: () -> Unit,
    onRetry: () -> Unit,
) {
    val listState = rememberLazyListState()
    val isNearEnd by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val lastVisibleItem = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
            layoutInfo.totalItemsCount > 0 && lastVisibleItem >= layoutInfo.totalItemsCount - 4
        }
    }
    LaunchedEffect(isNearEnd, items.size) { if (isNearEnd) onLoadMore() }

    LazyColumn(
        state = listState,
        contentPadding = contentPadding(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize(),
    ) {
        item { SectionLabel(label) }
        items(items, key = { it.id }) { pokemon ->
            PokemonListCard(pokemon, onClick = { onPokemonClick(pokemon.id) })
        }
        if (footer.visible) {
            item { ListFooter(footer, onRetry) }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        color = InkMuted,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(start = 4.dp, top = 12.dp, bottom = 4.dp),
    )
}

@Composable
private fun ListFooter(footer: Footer, onRetry: () -> Unit) {
    Box(Modifier.fillMaxWidth().padding(vertical = 16.dp), contentAlignment = Alignment.Center) {
        when {
            footer.loading -> CircularProgressIndicator(Modifier.size(28.dp), color = PokedexRed, strokeWidth = 3.dp)
            footer.error != null -> TextButton(onClick = onRetry) {
                Text("Couldn’t load more. Tap to retry", color = PokedexRed, fontWeight = FontWeight.Bold)
            }
            footer.end -> Text("You’ve seen them all!", color = InkMuted, fontSize = 13.sp)
        }
    }
}

// ───────────────────────────────────────────────────────────── skeleton

@Composable
private fun CollectionSkeleton(layout: ListLayout) {
    when (layout) {
        ListLayout.GRID -> LazyVerticalGrid(
            columns = GridCells.Adaptive(GridMinCell),
            userScrollEnabled = false,
            contentPadding = contentPadding(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            items(15) { Box(Modifier.fillMaxWidth().height(146.dp).clip(RoundedCornerShape(22.dp)).shimmer()) }
        }
        ListLayout.LIST -> LazyColumn(
            userScrollEnabled = false,
            contentPadding = contentPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            items(8) { Box(Modifier.fillMaxWidth().height(120.dp).clip(RoundedCornerShape(26.dp)).shimmer()) }
        }
    }
}
