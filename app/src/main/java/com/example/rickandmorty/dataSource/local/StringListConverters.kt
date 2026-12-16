package com.example.rickandmorty.dataSource.local

import androidx.room.TypeConverter

class StringListConverters {

    @TypeConverter
    fun fromStringList(value: List<String>?): String? {
        return value?.joinToString(",")
    }

    @TypeConverter
    fun toStringList(value: String?): List<String>? {
        return value?.split(",")
    }
}