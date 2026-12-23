package com.example.rickandmorty.ui

sealed interface UIState {
    object Loading: UIState
    data class Success(val models: List<ModelUI>): UIState
    data class Error(val message: String): UIState
}