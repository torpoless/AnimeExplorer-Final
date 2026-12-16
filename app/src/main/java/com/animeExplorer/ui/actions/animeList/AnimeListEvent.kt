package com.animeExplorer.ui.actions.animeList

sealed class AnimeListEvent {
    data class NavigateToAnimeDetails(val animeId: Int) : AnimeListEvent()
}
