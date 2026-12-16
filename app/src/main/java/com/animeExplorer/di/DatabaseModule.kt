package com.animeExplorer.di

import android.content.Context
import androidx.room.Room
import com.animeExplorer.util.AppConstants
import com.animeExplorer.data.local.AnimeDao
import com.animeExplorer.data.local.AnimeDatabase
import com.animeExplorer.data.local.AnimeDetailsDao
import org.koin.dsl.module

val databaseModule = module {
    single<AnimeDatabase> {
        Room.databaseBuilder(
            get<Context>(),
            AnimeDatabase::class.java,
            AppConstants.DATABASE_NAME
        ).build()
    }

    single<AnimeDao> {
        get<AnimeDatabase>().animeDao()
    }

    single<AnimeDetailsDao> {
        get<AnimeDatabase>().animeDetailsDao()
    }
}
