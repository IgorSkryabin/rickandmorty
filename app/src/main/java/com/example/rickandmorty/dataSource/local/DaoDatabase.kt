package com.example.rickandmorty.dataSource.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface DaoDatabase {

    @Query("SELECT * FROM characters")
    suspend fun getAll(): List<ModelEntity>

    @Insert(onConflict = androidx.room.OnConflictStrategy.REPLACE)
    suspend fun insertAll(character: List<ModelEntity>)
}