package com.example.rickandmorty.domain

import com.example.rickandmorty.common.DataResult
import com.example.rickandmorty.models.CharacterModel

interface BaseRepository {
    suspend fun getData(): DataResult<List<CharacterModel>>
}