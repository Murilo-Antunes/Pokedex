package com.naotendo.polkedex.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.naotendo.polkedex.data.repository.PokemonRepository
import com.naotendo.polkedex.domain.model.PokemonDetail
import com.naotendo.polkedex.util.toUserMessage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface DetailUiState {
    data object Loading : DetailUiState
    data class Success(val detail: PokemonDetail) : DetailUiState
    data class Error(val message: String) : DetailUiState
}

class DetailViewModel(
    private val repository: PokemonRepository,
    private val pokemonId: Int,
) : ViewModel() {

    private val _state = MutableStateFlow<DetailUiState>(DetailUiState.Loading)
    val state: StateFlow<DetailUiState> = _state.asStateFlow()

    init {
        load()
    }

    fun load() {
        _state.value = DetailUiState.Loading
        viewModelScope.launch {
            repository.getPokemonDetail(pokemonId).fold(
                onSuccess = { _state.value = DetailUiState.Success(it) },
                onFailure = { _state.value = DetailUiState.Error(it.toUserMessage()) },
            )
        }
    }
}
