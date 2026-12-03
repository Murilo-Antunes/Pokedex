package com.naotendo.polkedex.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.naotendo.polkedex.data.repository.PokemonRepository
import com.naotendo.polkedex.util.toUserMessage
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(private val repository: PokemonRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val searchQueryFlow = MutableStateFlow("")

    init {
        loadNextPage()
        observeSearch()
    }

    // ------------------------------------------------------------ paginação

    fun loadNextPage() {
        val currentState = _uiState.value
        if (currentState.isLoadingPage || currentState.endReached || currentState.isSearchActive) return

        _uiState.update { it.copy(isLoadingPage = true, error = null) }
        viewModelScope.launch {
            repository.getPokemonPage(offset = currentState.pokemons.size).fold(
                onSuccess = { page ->
                    _uiState.update {
                        it.copy(
                            pokemons = it.pokemons + page.items,
                            isLoadingPage = false,
                            endReached = !page.hasMore,
                        )
                    }
                },
                onFailure = { e ->
                    _uiState.update { it.copy(isLoadingPage = false, error = e.toUserMessage()) }
                },
            )
        }
    }

    fun retry() {
        _uiState.update { it.copy(error = null) }
        loadNextPage()
    }

    // ---------------------------------------------------------------- busca

    fun onQueryChange(newQuery: String) {
        _uiState.update {
            it.copy(
                query = newQuery,
                searchResults = if (newQuery.isBlank()) null else it.searchResults,
                searchError = if (newQuery.isBlank()) null else it.searchError,
            )
        }
        searchQueryFlow.value = newQuery
    }

    fun retrySearch() {
        viewModelScope.launch { runSearch(_uiState.value.query.trim()) }
    }

    @OptIn(FlowPreview::class)
    private fun observeSearch() {
        viewModelScope.launch {
            searchQueryFlow
                .debounce(SEARCH_DEBOUNCE_MS)
                .map { it.trim() }
                .distinctUntilChanged()
                .collectLatest { trimmedQuery -> runSearch(trimmedQuery) } // cancela a busca anterior
        }
    }

    private suspend fun runSearch(query: String) {
        if (query.isEmpty()) {
            _uiState.update { it.copy(searchResults = null, isSearching = false, searchError = null) }
            return
        }
        _uiState.update { it.copy(isSearching = true, searchError = null) }
        repository.search(query).fold(
            onSuccess = { results ->
                _uiState.update { it.copy(searchResults = results, isSearching = false) }
            },
            onFailure = { e ->
                _uiState.update { it.copy(isSearching = false, searchError = e.toUserMessage()) }
            },
        )
    }

    // --------------------------------------------------------------- layout

    fun toggleLayout() {
        _uiState.update {
            it.copy(layout = if (it.layout == ListLayout.GRID) ListLayout.LIST else ListLayout.GRID)
        }
    }

    private companion object {
        const val SEARCH_DEBOUNCE_MS = 400L
    }
}
