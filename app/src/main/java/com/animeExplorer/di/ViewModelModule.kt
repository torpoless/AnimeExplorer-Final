package com.animeExplorer.di

import com.animeExplorer.data.repository.AnimeRepository
import com.animeExplorer.ui.viewmodel.AnimeDetailsViewModel
import com.animeExplorer.ui.viewmodel.AnimeListViewModel
import kotlinx.coroutines.Dispatchers
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module

val viewModelModule = module {
    viewModel<AnimeListViewModel> {
        AnimeListViewModel(
            repository = get<AnimeRepository>(),
            mainDispatcher = Dispatchers.Main
        )
    }

    viewModel<AnimeDetailsViewModel> {
        AnimeDetailsViewModel(
            repository = get<AnimeRepository>(),
            mainDispatcher = Dispatchers.Main
        )
    }
}
