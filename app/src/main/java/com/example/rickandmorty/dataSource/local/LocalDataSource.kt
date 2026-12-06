package com.example.rickandmorty.dataSource.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.util.Log
import coil3.ImageLoader
import coil3.asDrawable
import coil3.request.ImageRequest
import coil3.request.allowHardware
import com.example.rickandmorty.common.DataResult
import com.example.rickandmorty.models.CharacterModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds
import kotlin.collections.forEach

class LocalDataSource @Inject constructor(
    private val daoDatabase: DaoDatabase,
    @param:ApplicationContext private val context: Context
) {

    var lastUpdate: Long = 0

    suspend fun getData() : DataResult<List<CharacterModel>> {
        Log.e("LocalDataSource___________________","${daoDatabase.getAll()}")

        try {
            delay(800.milliseconds)

            val rawCharacters = daoDatabase.getAll()

            val characters = rawCharacters.map { character ->
                val localFile = File(context.filesDir, "${character.id}.jpg")
                if (localFile.exists()) {
                    character.copy(image = localFile.absolutePath)
                } else {
                    character
                }
            }

            return DataResult.Success(characters)

        } catch(ce: CancellationException) {
            throw ce
        } catch(_: Exception) {
            return DataResult.Error("Error load from database")
        }
    }

    suspend fun saveAll(result: DataResult.Success<List<CharacterModel>>) {
        daoDatabase.insertAll(result.characters)
        lastUpdate = System.currentTimeMillis()
        saveImage(result.characters)
    }

    suspend fun saveImage(characters: List<CharacterModel>) {

        val loader = ImageLoader(context)

        characters.forEach { character ->
            val request = ImageRequest.Builder(context)
                .data(character.image)
                .allowHardware(false)
                .build()

            val result = loader.execute(request)
            val image = result.image

            if (image != null) {
                val file = File(context.filesDir, "${character.id}.jpg")
                FileOutputStream(file).use { outputStream ->
                    val bitmap = (image.asDrawable(context.resources) as? BitmapDrawable)?.bitmap
                    bitmap?.compress(Bitmap.CompressFormat.JPEG, 100, outputStream)
                }
            }
        }
    }
}