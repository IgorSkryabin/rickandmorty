package com.example.rickandmorty.domain

import android.util.Log
import com.example.rickandmorty.common.DataResult
import javax.inject.Inject

class GetCharactersUseCase @Inject constructor(
    private val dataSourceRepo: BaseRepository,
) {
    suspend fun getData() : DataResult<List<ModelDomain>> {
        Log.e("executeUseCase___________________","executeUseCase_______________")
        return dataSourceRepo.getData()
    }
}