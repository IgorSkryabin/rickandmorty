package com.example.rickandmorty.dataSource

import com.example.rickandmorty.common.DataResult
import com.example.rickandmorty.dataSource.local.LocalDataSource
import com.example.rickandmorty.dataSource.remote.RemoteDataSource
import com.example.rickandmorty.domain.BaseRepository
import com.example.rickandmorty.domain.ModelDomain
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
): BaseRepository {
    private var isCacheDirty = false
    private val cacheTimeout = 5 * 60 * 1000
    override suspend fun getData() : DataResult<List<ModelDomain>> {

        val isConnected = connectivityManager.observeNetworkStatus.first()

        if (!isConnected) {
            return withContext(Dispatchers.IO) {
                val local = localDataSource.getData()
                val result: DataResult<List<ModelDomain>> = when(local) {
                    is DataResult.Success -> DataResult.Success(local.modelsList.toDomain())
                    is DataResult.Error -> local
                }
                return@withContext result
            }
        }


        checkCacheDirty()

        return withContext(Dispatchers.IO) {

            val localData = localDataSource.getData()

            if (localData is DataResult.Success && localData.modelsList.isNotEmpty() && !isCacheDirty) {
                DataResult.Success(localData.modelsList.toDomain())
            } else {
                val remoteData = remoteDataSource.getData()
                if (remoteData is DataResult.Success) {
                    CoroutineScope(Dispatchers.IO).launch {
                        rewriteLocalStorage(DataResult.Success(remoteData.modelsList.toDomain()))
                        isCacheDirty = false
                    }
                }
                val result: DataResult<List<ModelDomain>> = when(remoteData) {
                    is DataResult.Success -> DataResult.Success(remoteData.modelsList.toDomain())
                    is DataResult.Error -> remoteData
                }
                result
            }
        }
    }
    fun checkCacheDirty() {
        isCacheDirty = System.currentTimeMillis() - localDataSource.lastUpdate > cacheTimeout
    }

    suspend fun rewriteLocalStorage(result: DataResult.Success<List<ModelDomain>>) {
        localDataSource.saveAll(DataResult.Success(result.modelsList.toEntity()))
    }
}