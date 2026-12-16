package com.example.rickandmorty.domain

data class ModelDomain(
    val id: Int? = null,
    val name: String? = null,
    val status: String? = null,
    val species: String? = null,
    val type: String? = null,
    val gender: String? = null,
    val origin: OriginDomain? = OriginDomain(),
    val location: LocationDomain? = LocationDomain(),
    val image: String? = null,
    val episode: List<String> = listOf(),
    val url: String? = null,
    val created: String? = null,
)
data class OriginDomain(
    val name: String? = null,
    val url: String? = null,
)
data class LocationDomain(
    val name: String? = null,
    val url: String? = null,
)
