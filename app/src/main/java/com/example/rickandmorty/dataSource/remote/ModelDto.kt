package com.example.rickandmorty.dataSource.remote

import com.squareup.moshi.JsonClass
import kotlinx.serialization.Serializable

@JsonClass(generateAdapter = true)
data class ModelDto(
    val info: PageInfo? = PageInfo(),
    val results: List<CharacterDto>? = mutableListOf()
)
@JsonClass(generateAdapter = true)
data class PageInfo(
    val count: Int? = null,
    val pages: Int? = null,
    val next: String? = null,
    val prev: String? = null,
    val results: List<CharacterDto> = listOf()
)
@JsonClass(generateAdapter = true)
@Serializable
data class CharacterDto(
    val id: Int? = null,
    val name: String? = null,
    val status: String? = null,
    val species: String? = null,
    val type: String? = null,
    val gender: String? = null,
    val origin: OriginDto? = OriginDto(),
    val location: LocationDto? = LocationDto(),
    val image: String? = null,
    val episode: List<String> = listOf(),
    val url: String? = null,
    val created: String? = null,
)
@JsonClass(generateAdapter = true)
@Serializable
data class OriginDto(
    val name: String? = null,
    val url: String? = null,
)
@JsonClass(generateAdapter = true)
@Serializable
data class LocationDto(
    val name: String? = null,
    val url: String? = null,
)