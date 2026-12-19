package com.example.rickandmorty.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.rickandmorty.common.DataResult
import com.example.rickandmorty.domain.GetCharactersUseCase
import com.example.rickandmorty.ui.UiState
import com.example.rickandmorty.ui.toPresentation
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CharsViewModel @Inject constructor(
    private val getCharactersUseCase: GetCharactersUseCase
): ViewModel() {

    private val mSearchField = MutableStateFlow("")
    val searchField: StateFlow<String> = mSearchField.asStateFlow()
    private val mIsRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = mIsRefreshing.asStateFlow()

    private val mSelectedFilters = MutableStateFlow<Map<String, String?>>(
        mapOf(
            "Status" to null,
            "Gender" to null,
            "Species" to null,
            "Origin" to null,
            "Location" to null
        )
    )
    val selectedFilters: StateFlow<Map<String, String?>> = mSelectedFilters.asStateFlow()

    private val mState = MutableStateFlow<UiState>(UiState.Loading)
    val state: StateFlow<UiState> = combine(
        mState,
        searchField,
        selectedFilters,
    ) { uiState, query, filters ->
        when (uiState) {
            is UiState.Loading -> UiState.Loading
            is UiState.Error -> uiState
            is UiState.Success -> {
                val statusFilter = filters["Status"]
                val genderFilter = filters["Gender"]
                val speciesFilter = filters["Species"]
                val originFilter = filters["Origin"]
                val locationFilter = filters["Location"]

                val filtered = uiState.models.filter { char ->
                    val matchesQuery = query.isBlank() ||
                            char.name?.lowercase()?.contains(query.lowercase()) == true
                    val matchesStatus = statusFilter == null ||
                            char.status.equals(statusFilter, ignoreCase = true)
                    val matchesGender = genderFilter == null ||
                            char.gender.equals(genderFilter, ignoreCase = true)
                    val matchesSpecies = speciesFilter == null ||
                            char.species.equals(speciesFilter, ignoreCase = true)
                    val matchesOrigin = originFilter == null ||
                            char.origin?.name.equals(originFilter, ignoreCase = true)
                    val matchesLocation = locationFilter == null ||
                            char.location?.name.equals(locationFilter, ignoreCase = true)

                    matchesQuery && matchesStatus && matchesGender && matchesSpecies && matchesOrigin && matchesLocation
                }
                UiState.Success(filtered)
            }
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        UiState.Loading
    )

    val unfilteredState: StateFlow<UiState> = mState.asStateFlow()

    fun onRefresh() {
        viewModelScope.launch {
            mIsRefreshing.value = true
            mSearchField.value = ""
            clearFilters()
            getData()
        }
    }

    fun setStatusFilter(status: String?) {
        mSelectedFilters.update { it + ("Status" to status) }
    }
    fun setGenderFilter(gender: String?) {
        mSelectedFilters.update { it + ("Gender" to gender) }
    }
    fun setSpeciesFilter(species: String?) {
        mSelectedFilters.update { it + ("Species" to species) }
    }
    fun setOriginFilter(origin: String?) {
        mSelectedFilters.update { it + ("Origin" to origin) }
    }
    fun setLocationFilter(location: String?) {
        mSelectedFilters.update { it + ("Location" to location) }
    }

    fun clearFilters() {
        mSelectedFilters.value = mapOf(
            "Status" to null,
            "Gender" to null,
            "Species" to null,
            "Origin" to null,
            "Location" to null
        )
    }

    init {
        viewModelScope.launch {
            getData()
        }
    }

    fun searchByTextField(text: String) {
        mSearchField.value = text
    }

    suspend fun getData() {

        if(!isRefreshing.value) mState.value = UiState.Loading

        val result = getCharactersUseCase.getData()

        when(result) {
            is DataResult.Success ->
                mState.value = UiState.Success(result.modelsList.toPresentation())
            is DataResult.Error ->
                mState.value = UiState.Error(result.message)
        }
        mIsRefreshing.value = false
    }
}