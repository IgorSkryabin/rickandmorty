package com.example.rickandmorty.domain

import android.util.Log
import com.example.rickandmorty.common.DataResult
import com.example.rickandmorty.dataSource.DataSourceRepo
import com.example.rickandmorty.models.CharacterModel
import javax.inject.Inject

class GetCharactersUseCase @Inject constructor(
    private val dataSourceRepo: DataSourceRepo,
) {
    suspend fun getData() : DataResult<List<CharacterModel>> {
        Log.e("executeUseCase___________________","executeUseCase_______________")
        return dataSourceRepo.getData()
    }
}