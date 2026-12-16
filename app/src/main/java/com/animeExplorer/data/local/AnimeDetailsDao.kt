package com.animeExplorer.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface AnimeDetailsDao {
    @Query("SELECT * FROM anime_details WHERE id = :animeId")
    suspend fun getAnimeDetails(animeId: Int): AnimeDetailsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnimeDetails(animeDetails: AnimeDetailsEntity)
}
