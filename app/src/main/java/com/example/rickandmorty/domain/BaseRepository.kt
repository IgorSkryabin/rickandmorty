package com.example.rickandmorty.domain

import com.example.rickandmorty.common.DataResult

interface BaseRepository {
    suspend fun getData(): DataResult<List<ModelDomain>>
}