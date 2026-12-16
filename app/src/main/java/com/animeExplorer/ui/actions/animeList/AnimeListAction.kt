package com.animeExplorer.ui.actions.animeList

sealed class AnimeListAction {
    data class LoadAnimeList(val forceRefresh: Boolean = false) : AnimeListAction()

    object RetryLoadAnimeList : AnimeListAction()
}
