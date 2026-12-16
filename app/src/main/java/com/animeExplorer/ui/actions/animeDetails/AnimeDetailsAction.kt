package com.animeExplorer.ui.actions.animeDetails

sealed class AnimeDetailsAction {
    data class LoadAnimeDetails(val animeId: Int, val forceRefresh: Boolean = false) : AnimeDetailsAction()

    data class RetryLoadAnimeDetails(val animeId: Int) : AnimeDetailsAction()
}
