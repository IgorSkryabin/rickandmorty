package com.example.rickandmorty.ui

import com.example.rickandmorty.domain.LocationDomain
import com.example.rickandmorty.domain.ModelDomain
import com.example.rickandmorty.domain.OriginDomain

fun List<ModelDomain>.toPresentation() =
    this.map { domainModel ->
        ModelUI(
            id = domainModel.id,
            name = domainModel.name,
            status = domainModel.status,
            species = domainModel.species,
            type = domainModel.type,
            gender = domainModel.gender,
            origin = domainModel.origin?.toPresentation(),
            location = domainModel.location?.toPresentation(),
            image = domainModel.image,
            episode = domainModel.episode,
            url = domainModel.url,
            created = domainModel.created
        )
    }
fun OriginDomain.toPresentation() =
    OriginUI(
        name = this.name,
        url = this.url
    )
fun LocationDomain.toPresentation() =
    LocationUI(
        name = this.name,
        url = this.url
    )
