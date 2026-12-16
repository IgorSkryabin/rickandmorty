package com.example.rickandmorty.dataSource.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(entities = [ModelEntity::class], version = 1)
@TypeConverters(StringListConverters::class)
abstract class AppDatabase: RoomDatabase() {
    abstract fun provideDaoDatabase() : DaoDatabase
}