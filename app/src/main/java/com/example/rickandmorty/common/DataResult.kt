package com.example.rickandmorty.common

sealed interface DataResult<out O> {
    data class Success<out O>(val characters: O) : DataResult<O>
    data class Error(val message: String) : DataResult<Nothing>
}