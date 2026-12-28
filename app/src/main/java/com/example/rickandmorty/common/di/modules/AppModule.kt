package com.example.rickandmorty.common.di.modules

import android.content.Context
import androidx.room.Room
import com.example.rickandmorty.domain.BaseRepository
import com.example.rickandmorty.dataSource.NetworkMonitorImpl
import com.example.rickandmorty.dataSource.DataSourceRepo
import com.example.rickandmorty.dataSource.NetworkMonitor
import com.example.rickandmorty.dataSource.local.AppDatabase
import com.example.rickandmorty.dataSource.local.DaoDatabase
import com.example.rickandmorty.dataSource.local.LocalDataSource
import com.example.rickandmorty.dataSource.remote.RemoteApi
import com.example.rickandmorty.dataSource.remote.RemoteDataSource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class AppModule {
    @Provides
    fun provideRepo(
        localDataSource: LocalDataSource,
        remoteDataSource: RemoteDataSource,
        networkMonitorImpl: NetworkMonitorImpl
    ): BaseRepository {
        return DataSourceRepo(
            localDataSource,
            remoteDataSource,
            networkMonitorImpl
        )
    }
    @Singleton
    @Provides
    fun provideConnectivityManager(
        @ApplicationContext context: Context
    ): NetworkMonitor {
        return NetworkMonitorImpl(context)
    }

    @Singleton
    @Provides
    fun provideDaoDatabase(@ApplicationContext context: Context): DaoDatabase {
        val db = Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "characters"
        ).build()
        return db.provideDaoDatabase()
    }

    @Singleton
    @Provides
    fun provideRetrofitApi(): RemoteApi {
        val BASE_URL = "https://rickandmortyapi.com/api/"
        val httpClient = OkHttpClient.Builder()
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .build()
        val json = Json { ignoreUnknownKeys = true }
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(httpClient)
            .addConverterFactory(
                json.asConverterFactory("application/json".toMediaType())
            )
            .build()
            .create(RemoteApi::class.java)
    }
}