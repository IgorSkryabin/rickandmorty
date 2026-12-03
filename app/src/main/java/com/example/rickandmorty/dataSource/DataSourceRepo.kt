package com.example.rickandmorty.dataSource

import com.example.rickandmorty.common.ConnectivityManager
import com.example.rickandmorty.common.DataResult
import com.example.rickandmorty.dataSource.local.LocalDataSource
import com.example.rickandmorty.dataSource.remote.RemoteDataSource
import com.example.rickandmorty.models.CharacterModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DataSourceRepo @Inject constructor(
    private val localDataSource: LocalDataSource,
    private val remoteDataSource: RemoteDataSource,
    private val connectivityManager: ConnectivityManager
) {
    private var isCacheDirty = false
    private val cacheTimeout = 5 * 60 * 1000
    suspend fun getData() : DataResult<List<CharacterModel>> {

        val isConnected = connectivityManager.observeNetworkStatus.first()

        if (!isConnected) {
            return withContext(Dispatchers.IO) {
                localDataSource.getData()
            }
        }

        val localData = localDataSource.getData()

        checkCacheDirty()

        return withContext(Dispatchers.IO) {
            if (localData is DataResult.Success && localData.characters.isNotEmpty() && !isCacheDirty) {
                localData
            } else {
                val remoteData = remoteDataSource.getData()
                if (remoteData is DataResult.Success) {
                    CoroutineScope(Dispatchers.IO).launch {
                        rewriteLocalStorage(remoteData)
                        isCacheDirty = false
                    }
                }
                remoteData
            }
        }
    }
    fun checkCacheDirty() {
        isCacheDirty = System.currentTimeMillis() - localDataSource.lastUpdate > cacheTimeout
    }
    suspend fun saveData(characterModel: CharacterModel) {
        localDataSource.saveData(characterModel)
    }
    suspend fun rewriteLocalStorage(charactersList: List<CharacterModel>) {
        charactersList.forEach { saveData(it) }
    }
}