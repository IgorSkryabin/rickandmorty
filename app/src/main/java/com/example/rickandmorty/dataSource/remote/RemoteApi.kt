package com.example.rickandmorty.dataSource.remote

import retrofit2.http.GET
import retrofit2.http.Path

interface RemoteApi {

    @GET("character")
    suspend fun getBaseCharsInfo() : ModelDto

    @GET("character/{ids}")
    suspend fun getCharsCount(
        @Path("ids") ids: String?
    ) : List<CharacterDto>
}