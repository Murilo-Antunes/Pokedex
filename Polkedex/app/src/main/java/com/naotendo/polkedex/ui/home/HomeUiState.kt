package com.naotendo.polkedex.ui.home

import com.naotendo.polkedex.domain.model.Pokemon

enum class ListLayout { GRID, LIST }

data class HomeUiState(
    val query: String = "",
    val layout: ListLayout = ListLayout.GRID,
    // navegação paginada
    val pokemons: List<Pokemon> = emptyList(),
    val isLoadingPage: Boolean = false,
    val endReached: Boolean = false,
    val error: String? = null,
    // busca (null = ainda sem resultado)
    val searchResults: List<Pokemon>? = null,
    val isSearching: Boolean = false,
    val searchError: String? = null,
) {
    val isSearchActive: Boolean get() = query.isNotBlank()
}
