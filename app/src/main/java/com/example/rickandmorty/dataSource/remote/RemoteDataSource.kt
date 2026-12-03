package com.example.rickandmorty.dataSource.remote

import android.util.Log
import com.example.rickandmorty.common.DataResult
import com.example.rickandmorty.models.CharacterModel
import javax.inject.Inject

class RemoteDataSource @Inject constructor(
    private val remoteApi: RemoteApi
) {
    suspend fun getData() : DataResult<List<CharacterModel>> {
        Log.e("RemoteDataSource___________________","${remoteApi.getBaseCharsInfo()}")
        try {
            val count = (1..remoteApi.getBaseCharsInfo().info?.count!!)
                .toMutableList().joinToString(",")
            return DataResult.Success(remoteApi.getCharsCount(count))
        } catch (e: Exception) {
            return DataResult.Error("Data fetch failed")
        }
    }
}