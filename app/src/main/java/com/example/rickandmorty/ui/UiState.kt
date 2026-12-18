package com.example.rickandmorty.ui

sealed interface UiState {
    object Loading: UiState
    data class Success(val models: List<ModelUI>): UiState
    data class Error(val message: String): UiState
}