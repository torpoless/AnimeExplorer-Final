package com.animeExplorer.data.remote

import com.animeExplorer.util.AppConstants
import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class TopAnimeResponse(
    val data: List<AnimeItemDto>
) : Serializable

data class AnimeItemDto(
    @SerializedName(AppConstants.SERIAL_KEY_MAL_ID) val malId: Int,
    val title: String,
    val episodes: Int?,
    val score: Float?,
    val images: ImagesDto,
    val trailer: TrailerDto?
) : Serializable

data class ImagesDto(
    val jpg: ImageTypeDto
) : Serializable

data class ImageTypeDto(
    @SerializedName(AppConstants.SERIAL_KEY_IMAGE_URL) val imageUrl: String?,
    @SerializedName(AppConstants.SERIAL_KEY_LARGE_IMAGE_URL) val largeImageUrl: String?
) : Serializable

data class TrailerDto(
    val url: String?,
    @SerializedName(AppConstants.SERIAL_KEY_YOUTUBE_ID) val youtubeId: String?
) : Serializable

data class AnimeDetailsResponse(
    val data: AnimeDetailsDto
) : Serializable

data class AnimeDetailsDto(
    @SerializedName(AppConstants.SERIAL_KEY_MAL_ID) val malId: Int,
    val title: String,
    val synopsis: String?,
    val episodes: Int?,
    val score: Float?,
    val images: ImagesDto,
    val trailer: TrailerDto?,
    val genres: List<GenreDto>
) : Serializable

data class GenreDto(
    val name: String
) : Serializable

data class AnimeCharactersResponse(
    val data: List<CharacterWrapperDto>
) : Serializable

data class CharacterWrapperDto(
    val character: CharacterDto
) : Serializable

data class CharacterDto(
    val name: String
) : Serializable
