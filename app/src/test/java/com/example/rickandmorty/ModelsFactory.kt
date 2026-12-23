package com.example.rickandmorty

import com.example.rickandmorty.dataSource.local.LocationEntity
import com.example.rickandmorty.dataSource.local.ModelEntity
import com.example.rickandmorty.dataSource.local.OriginEntity
import com.example.rickandmorty.dataSource.remote.CharacterDto
import com.example.rickandmorty.dataSource.remote.LocationDto
import com.example.rickandmorty.dataSource.remote.OriginDto
import com.example.rickandmorty.domain.LocationDomain
import com.example.rickandmorty.domain.ModelDomain
import com.example.rickandmorty.domain.OriginDomain
import com.example.rickandmorty.ui.LocationUI
import com.example.rickandmorty.ui.ModelUI
import com.example.rickandmorty.ui.OriginUI

object ModelsFactory {

    fun createOriginDomain(
        name: String? = "Earth (C-137)",
        url: String? = "https://rickandmortyapi.com/api/location/1"
    ) = OriginDomain(name, url)

    fun createLocationDomain(
        name: String? = "Citadel of Ricks",
        url: String? = "https://rickandmortyapi.com/api/location/3"
    ) = LocationDomain(name, url)

    fun createOriginUI(
        name: String? = "Earth (C-137)",
        url: String? = "https://rickandmortyapi.com/api/location/1"
    ) = OriginUI(name, url)

    fun createLocationUI(
        name: String? = "Citadel of Ricks",
        url: String? = "https://rickandmortyapi.com/api/location/3"
    ) = LocationUI(name, url)

    fun createOriginDto(
        name: String? = "Earth (C-137)",
        url: String? = "https://rickandmortyapi.com/api/location/1"
    ) = OriginDto(name, url)

    fun createLocationDto(
        name: String? = "Citadel of Ricks",
        url: String? = "https://rickandmortyapi.com/api/location/3"
    ) = LocationDto(name, url)

    fun createOriginEntity(
        name: String? = "Earth (C-137)",
        url: String? = "https://rickandmortyapi.com/api/location/1"
    ) = OriginEntity(name, url)

    fun createLocationEntity(
        name: String? = "Citadel of Ricks",
        url: String? = "https://rickandmortyapi.com/api/location/3"
    ) = LocationEntity(name, url)

    fun createModelDomain(
        id: Int? = 1,
        name: String? = "Rick Sanchez",
        status: String? = "Alive",
        species: String? = "Human",
        type: String? = "",
        gender: String? = "Male",
        origin: OriginDomain? = createOriginDomain(),
        location: LocationDomain? = createLocationDomain(),
        image: String? = "https://rickandmortyapi.com/api/character/avatar/1.jpeg",
        episode: List<String> = listOf("https://rickandmortyapi.com/api/episode/1"),
        url: String? = "https://rickandmortyapi.com/api/character/1",
        created: String? = "2017-11-04T18:48:46.250Z"
    ) = ModelDomain(id, name, status, species, type, gender, origin, location, image, episode, url, created)

    fun createModelUI(
        id: Int? = 1,
        name: String? = "Rick Sanchez",
        status: String? = "Alive",
        species: String? = "Human",
        type: String? = "",
        gender: String? = "Male",
        origin: OriginUI? = createOriginUI(),
        location: LocationUI? = createLocationUI(),
        image: String? = "https://rickandmortyapi.com/api/character/avatar/1.jpeg",
        episode: List<String> = listOf("https://rickandmortyapi.com/api/episode/1"),
        url: String? = "https://rickandmortyapi.com/api/character/1",
        created: String? = "2017-11-04T18:48:46.250Z"
    ) = ModelUI(id, name, status, species, type, gender, origin, location, image, episode, url, created)

    fun createModelDto(
        id: Int? = 1,
        name: String? = "Rick Sanchez",
        status: String? = "Alive",
        species: String? = "Human",
        type: String? = "",
        gender: String? = "Male",
        origin: OriginDto? = createOriginDto(),
        location: LocationDto? = createLocationDto(),
        image: String? = "https://rickandmortyapi.com/api/character/avatar/1.jpeg",
        episode: List<String> = listOf("https://rickandmortyapi.com/api/episode/1"),
        url: String? = "https://rickandmortyapi.com/api/character/1",
        created: String? = "2017-11-04T18:48:46.250Z"
    ) = CharacterDto(id, name, status, species, type, gender, origin, location, image, episode, url, created)

    fun createModelEntity(
        id: Int = 1,
        name: String? = "Rick Sanchez",
        status: String? = "Alive",
        species: String? = "Human",
        type: String? = "",
        gender: String? = "Male",
        origin: OriginEntity? = createOriginEntity(),
        location: LocationEntity? = createLocationEntity(),
        image: String? = "https://rickandmortyapi.com/api/character/avatar/1.jpeg",
        episode: List<String> = listOf("https://rickandmortyapi.com/api/episode/1"),
        url: String? = "https://rickandmortyapi.com/api/character/1",
        created: String? = "2017-11-04T18:48:46.250Z"
    ) = ModelEntity(id, name, status, species, type, gender, origin, location, image, episode, url, created)
}
