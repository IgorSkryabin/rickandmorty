package com.example.rickandmorty.dataSource

import com.example.rickandmorty.dataSource.local.LocationEntity
import com.example.rickandmorty.dataSource.local.ModelEntity
import com.example.rickandmorty.dataSource.local.OriginEntity
import com.example.rickandmorty.dataSource.remote.CharacterDto
import com.example.rickandmorty.dataSource.remote.LocationDto
import com.example.rickandmorty.dataSource.remote.OriginDto
import com.example.rickandmorty.domain.ModelDomain
import com.example.rickandmorty.domain.OriginDomain
import com.example.rickandmorty.domain.LocationDomain

@JvmName("characterListToDomain")
fun List<CharacterDto>.toDomain() =
    this.map { remoteModel ->
        ModelDomain(
            id = remoteModel.id,
            name = remoteModel.name,
            status = remoteModel.status,
            species = remoteModel.species,
            type = remoteModel.type,
            gender = remoteModel.gender,
            origin = remoteModel.origin?.toDomain(),
            location = remoteModel.location?.toDomain(),
            image = remoteModel.image,
            episode = remoteModel.episode,
            url = remoteModel.url,
            created = remoteModel.created
        )
    }
fun OriginDto.toDomain() =
    OriginDomain(
        name = this.name,
        url = this.url
    )
fun LocationDto.toDomain() =
    LocationDomain(
        name = this.name,
        url = this.url
    )


@JvmName("modelEntityListToDomain")
fun List<ModelEntity>.toDomain() =
    this.map { localModel ->
        ModelDomain(
            id = localModel.id,
            name = localModel.name,
            status = localModel.status,
            species = localModel.species,
            type = localModel.type,
            gender = localModel.gender,
            origin = localModel.origin?.toDomain(),
            location = localModel.location?.toDomain(),
            image = localModel.image,
            episode = localModel.episode,
            url = localModel.url,
            created = localModel.created
        )
    }
fun OriginEntity.toDomain() =
    OriginDomain(
        name = this.name,
        url = this.url
    )
fun LocationEntity.toDomain() =
    LocationDomain(
        name = this.name,
        url = this.url
    )


fun List<ModelDomain>.toEntity() =
    this.map { localModel ->
        ModelEntity(
            id = localModel.id,
            name = localModel.name,
            status = localModel.status,
            species = localModel.species,
            type = localModel.type,
            gender = localModel.gender,
            origin = localModel.origin?.toEntity(),
            location = localModel.location?.toEntity(),
            image = localModel.image,
            episode = localModel.episode,
            url = localModel.url,
            created = localModel.created
        )
    }
fun OriginDomain.toEntity() =
    OriginEntity(
        name = this.name,
        url = this.url
    )
fun LocationDomain.toEntity() =
    LocationEntity(
        name = this.name,
        url = this.url
    )