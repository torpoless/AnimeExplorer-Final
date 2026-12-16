package com.animeExplorer.data.repository

import com.animeExplorer.data.local.AnimeDao
import com.animeExplorer.data.local.AnimeDetailsDao
import com.animeExplorer.data.local.AnimeDetailsEntity
import com.animeExplorer.data.local.AnimeEntity
import com.animeExplorer.data.remote.AnimeCharactersResponse
import com.animeExplorer.data.remote.AnimeDetailsDto
import com.animeExplorer.data.remote.AnimeItemDto
import com.animeExplorer.data.remote.ApiService
import com.animeExplorer.data.remote.NetworkStatus
import com.google.gson.Gson
import java.io.IOException
import java.net.UnknownHostException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class OfflineException : IOException()

class AnimeRepository(
    private val apiService: ApiService,
    private val networkStatus: NetworkStatus,
    private val animeDao: AnimeDao,
    private val animeDetailsDao: AnimeDetailsDao,
    private val gson: Gson,
    private val ioDispatcher: CoroutineDispatcher,
    private val defaultDispatcher: CoroutineDispatcher
) {
    suspend fun getTopAnime(forceRefresh: Boolean = false): Result<List<AnimeEntity>> = withContext(ioDispatcher) {
        try {
            val cached = animeDao.getAllAnime()
            if (!forceRefresh && cached.isNotEmpty()) {
                return@withContext Result.success(cached)
            }

            val response = try {
                apiService.getTopAnime()
            } catch (e: IOException) {
                if (networkStatus.isOnline()) throw e
                if (cached.isNotEmpty()) return@withContext Result.success(cached)
                throw OfflineException()
            }
            val animeEntities = withContext(defaultDispatcher) {
                response.data.map { it.toAnimeEntity() }
            }
            check(animeEntities.isNotEmpty()) { "Empty top anime response" }
            animeDao.insertAll(animeEntities)
            Result.success(animeEntities)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getAnimeDetails(animeId: Int, forceRefresh: Boolean = false): Result<AnimeDetailsEntity> = withContext(ioDispatcher) {
        try {
            if (!forceRefresh) {
                val cachedDetails = animeDetailsDao.getAnimeDetails(animeId)
                if (cachedDetails != null) {
                    return@withContext Result.success(cachedDetails)
                }
            }

            val detailsResponse = apiService.getAnimeDetails(animeId)
            val charactersResponse = try {
                apiService.getAnimeCharacters(animeId)
            } catch (_: Exception) {
                AnimeCharactersResponse(emptyList())
            }

            val animeDetailsEntity = withContext(defaultDispatcher) {
                detailsResponse.data.toAnimeDetailsEntity(
                    charactersResponse.data.map { it.character.name },
                    gson
                )
            }
            animeDetailsDao.insertAnimeDetails(animeDetailsEntity)
            Result.success(animeDetailsEntity)
        } catch (e: UnknownHostException) {
            val cachedDetails = animeDetailsDao.getAnimeDetails(animeId)
            if (cachedDetails != null) {
                Result.success(cachedDetails)
            } else {
                Result.failure(e)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun AnimeItemDto.toAnimeEntity(): AnimeEntity {
        return AnimeEntity(
            id = malId,
            title = title,
            episodes = episodes,
            score = score,
            imageUrl = images.jpg.imageUrl,
            largeImageUrl = images.jpg.largeImageUrl,
            youtubeId = trailer?.youtubeId
        )
    }

    private fun AnimeDetailsDto.toAnimeDetailsEntity(
        characters: List<String>,
        gson: Gson
    ): AnimeDetailsEntity {
        return AnimeDetailsEntity(
            id = malId,
            title = title,
            synopsis = synopsis,
            episodes = episodes,
            score = score,
            imageUrl = images.jpg.imageUrl,
            largeImageUrl = images.jpg.largeImageUrl,
            youtubeId = trailer?.youtubeId,
            genres = gson.toJson(genres.map { it.name }),
            characters = gson.toJson(characters)
        )
    }
}
