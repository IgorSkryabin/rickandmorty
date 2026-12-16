package com.example.rickandmorty.dataSource.local

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "characters")
data class ModelEntity(
    @PrimaryKey val id: Int? = null,
    @ColumnInfo("name") val name: String? = null,
    @ColumnInfo("status") val status: String? = null,
    @ColumnInfo("species") val species: String? = null,
    @ColumnInfo("type") val type: String? = null,
    @ColumnInfo("gender") val gender: String? = null,
    @Embedded val origin: OriginEntity? = OriginEntity(),
    @Embedded val location: LocationEntity? = LocationEntity(),
    @ColumnInfo("image") val image: String? = null,
    @ColumnInfo("episode") val episode: List<String> = listOf(),
    @ColumnInfo("url") val url: String? = null,
    @ColumnInfo("created") val created: String? = null,
)
data class OriginEntity(
    @ColumnInfo("origin") val name: String? = null,
    @ColumnInfo("origin url") val url: String? = null,
)
data class LocationEntity(
    @ColumnInfo("location") val name: String? = null,
    @ColumnInfo("location url") val url: String? = null,
)