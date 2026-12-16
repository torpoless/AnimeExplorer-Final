package com.animeExplorer.di

import android.net.ConnectivityManager
import com.animeExplorer.data.local.AnimeDao
import com.animeExplorer.data.local.AnimeDetailsDao
import com.animeExplorer.data.remote.AndroidNetworkStatus
import com.animeExplorer.data.remote.ApiService
import com.animeExplorer.data.remote.NetworkStatus
import com.animeExplorer.data.repository.AnimeRepository
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val repositoryModule = module {
    single<NetworkStatus> {
        AndroidNetworkStatus(checkNotNull(androidContext().getSystemService(ConnectivityManager::class.java)))
    }

    single<AnimeRepository> {
        AnimeRepository(
            apiService = get<ApiService>(),
            networkStatus = get(),
            animeDao = get<AnimeDao>(),
            animeDetailsDao = get<AnimeDetailsDao>(),
            gson = get<Gson>(),
            ioDispatcher = Dispatchers.IO,
            defaultDispatcher = Dispatchers.Default
        )
    }
}
