package com.animeExplorer

import com.animeExplorer.data.local.AnimeDao
import com.animeExplorer.data.local.AnimeDetailsDao
import com.animeExplorer.data.local.AnimeDetailsEntity
import com.animeExplorer.data.local.AnimeEntity
import com.animeExplorer.data.remote.*
import com.animeExplorer.data.repository.AnimeRepository
import com.animeExplorer.ui.viewmodel.AnimeListError
import com.animeExplorer.ui.viewmodel.AnimeListViewModel
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.*
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.net.SocketTimeoutException
import java.net.UnknownHostException

class AnimeListTest {
    private val item = AnimeEntity(1, "Example", 12, 8f, null, null, null)
    private var cache = emptyList<AnimeEntity>()
    private var online = false
    private var calls = 0
    private var response: () -> TopAnimeResponse = { throw UnknownHostException() }

    private val api = object : ApiService {
        override suspend fun getTopAnime(): TopAnimeResponse {
            calls++
            return response()
        }
        override suspend fun getAnimeDetails(animeId: Int): AnimeDetailsResponse = error("Unused")
        override suspend fun getAnimeCharacters(animeId: Int): AnimeCharactersResponse = error("Unused")
    }

    private val dao = object : AnimeDao {
        override suspend fun getAllAnime() = cache
        override suspend fun insertAll(anime: List<AnimeEntity>) { cache = anime }
        override suspend fun deleteAll() { cache = emptyList() }
    }

    private val details = object : AnimeDetailsDao {
        override suspend fun getAnimeDetails(id: Int): AnimeDetailsEntity? = null
        override suspend fun insertAnimeDetails(animeDetails: AnimeDetailsEntity) = error("Unused")
    }

    private fun viewModel(): AnimeListViewModel {
        val dispatcher = Dispatchers.Unconfined
        val repository = AnimeRepository(api, NetworkStatus { online }, dao, details, Gson(), dispatcher, dispatcher)
        return AnimeListViewModel(repository, dispatcher)
    }

    @Test
    fun offlineWithoutCache() {
        val state = viewModel().state.value
        assertEquals(AnimeListError.OFFLINE, state.error)
        assertFalse(state.isLoading)
        assertEquals(1, calls)
    }

    @Test
    fun cachedListSurvivesOfflineRefresh() {
        cache = listOf(item)
        val model = viewModel()
        assertEquals(0, calls)
        assertEquals(cache, model.state.value.animeList)
        model.refresh()
        assertEquals(1, calls)
        assertNull(model.state.value.error)
        assertEquals(listOf(item), model.state.value.animeList)
    }

    @Test
    fun dnsFailureWithInternetIsNotOffline() {
        online = true
        assertEquals(AnimeListError.LOAD_FAILED, viewModel().state.value.error)
    }

    @Test
    fun serviceUnavailableShowsLoadFailure() {
        online = true
        response = {
            throw HttpException(Response.error<TopAnimeResponse>(503, "Service Unavailable".toResponseBody()))
        }
        val state = viewModel().state.value
        assertEquals(AnimeListError.LOAD_FAILED, state.error)
        assertFalse(state.isLoading)
    }

    @Test
    fun timeoutWithInternetIsNotOffline() {
        online = true
        response = { throw SocketTimeoutException() }
        assertEquals(AnimeListError.LOAD_FAILED, viewModel().state.value.error)
    }

    @Test
    fun invalidResponseIsNotOffline() {
        response = { error("Malformed response") }
        assertEquals(AnimeListError.LOAD_FAILED, viewModel().state.value.error)
    }

    @Test
    fun emptyTopDoesNotLeaveBlankScreen() {
        online = true
        response = { TopAnimeResponse(emptyList()) }
        assertEquals(AnimeListError.LOAD_FAILED, viewModel().state.value.error)
    }

    @Test
    fun retryReplacesErrorAndSavesList() {
        val model = viewModel()
        assertEquals(AnimeListError.OFFLINE, model.state.value.error)
        online = true
        response = {
            val images = ImagesDto(ImageTypeDto(null, null))
            TopAnimeResponse(listOf(AnimeItemDto(1, "Example", 12, 8f, images, null)))
        }
        model.refresh()
        val state = model.state.value
        assertEquals(2, calls)
        assertNull(state.error)
        assertFalse(state.isRefreshing)
        assertEquals(listOf(item), state.animeList)
        assertEquals(state.animeList, cache)
    }
}
