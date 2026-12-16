package com.animeExplorer.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.animeExplorer.data.local.AnimeEntity
import com.animeExplorer.data.repository.AnimeRepository
import com.animeExplorer.data.repository.OfflineException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class AnimeListError { OFFLINE, LOAD_FAILED }

data class AnimeListState(
    val animeList: List<AnimeEntity> = emptyList(),
    val isLoading: Boolean = true,
    val error: AnimeListError? = null,
    val isRefreshing: Boolean = false
)

class AnimeListViewModel(
    private val repository: AnimeRepository,
    private val mainDispatcher: CoroutineDispatcher
) : ViewModel() {
    private val _state = MutableStateFlow(AnimeListState())
    val state: StateFlow<AnimeListState> = _state.asStateFlow()

    init {
        loadAnimeList()
    }

    fun loadAnimeList(forceRefresh: Boolean = false) {
        viewModelScope.launch(mainDispatcher) {
            _state.value = _state.value.copy(
                isLoading = !forceRefresh,
                isRefreshing = forceRefresh,
                error = null
            )

            repository.getTopAnime(forceRefresh)
                .onSuccess { animeList ->
                    _state.value = _state.value.copy(
                        animeList = animeList,
                        isLoading = false,
                        isRefreshing = false,
                        error = null
                    )
                }
                .onFailure { exception ->
                    _state.value = _state.value.copy(
                        isLoading = false,
                        isRefreshing = false,
                        error = if (exception is OfflineException) {
                            AnimeListError.OFFLINE
                        } else {
                            AnimeListError.LOAD_FAILED
                        }
                    )
                }
        }
    }

    fun refresh() {
        loadAnimeList(forceRefresh = true)
    }
}
