package com.animeExplorer.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.animeExplorer.data.local.AnimeDetailsEntity
import com.animeExplorer.data.repository.AnimeRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AnimeDetailsState(
    val animeDetails: AnimeDetailsEntity? = null,
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null
)

class AnimeDetailsViewModel(
    private val repository: AnimeRepository,
    private val mainDispatcher: CoroutineDispatcher
) : ViewModel() {
    private val _state = MutableStateFlow(AnimeDetailsState())
    val state: StateFlow<AnimeDetailsState> = _state.asStateFlow()

    fun loadAnimeDetails(animeId: Int, forceRefresh: Boolean = false) {
        viewModelScope.launch(mainDispatcher) {
            _state.value = _state.value.copy(
                isLoading = !forceRefresh,
                isRefreshing = forceRefresh,
                error = null
            )

            repository.getAnimeDetails(animeId, forceRefresh)
                .onSuccess { animeDetails ->
                    _state.value = _state.value.copy(
                        animeDetails = animeDetails,
                        isLoading = false,
                        isRefreshing = false,
                        error = null
                    )
                }
                .onFailure { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        isRefreshing = false,
                        error = exception.message ?: "Failed to load anime details"
                    )
                }
        }
    }

    fun refreshAnimeDetails(animeId: Int) {
        loadAnimeDetails(animeId, forceRefresh = true)
    }
}
