package com.animeExplorer.data.remote

import com.animeExplorer.util.AppConstants
import retrofit2.http.GET
import retrofit2.http.Path

interface ApiService {
    @GET(AppConstants.TOP_ANIME_ENDPOINT)
    suspend fun getTopAnime(): TopAnimeResponse

    @GET(AppConstants.ANIME_DETAILS_ENDPOINT)
    suspend fun getAnimeDetails(@Path("id") id: Int): AnimeDetailsResponse

    @GET(AppConstants.ANIME_CHARACTERS_ENDPOINT)
    suspend fun getAnimeCharacters(@Path("id") id: Int): AnimeCharactersResponse

}
