package com.example.rickandmorty.ui

import com.example.rickandmorty.ModelsFactory
import com.example.rickandmorty.common.DataResult
import com.example.rickandmorty.domain.GetCharactersUseCase
import com.example.rickandmorty.domain.ModelDomain
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CharsViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val getCharactersUseCase: GetCharactersUseCase = mockk()

    private val rickDomain = ModelsFactory.createModelDomain(
        name = "Rick Sanchez",
        status = "Alive",
        species = "Human",
        gender = "Male",
        origin = ModelsFactory.createOriginDomain(name = "Earth (C-137)"),
        location = ModelsFactory.createLocationDomain(name = "Citadel of Ricks")
    )

    private val mortyDomain = ModelsFactory.createModelDomain(
        name = "Morty Smith",
        status = "Alive",
        species = "Human",
        gender = "Male",
        origin = ModelsFactory.createOriginDomain(name = "Earth (C-137)"),
        location = ModelsFactory.createLocationDomain(name = "Earth (Replacement Dimension)")
    )

    private val birdpersonDomain = ModelsFactory.createModelDomain(
        name = "Birdperson",
        status = "Dead",
        species = "Birdperson",
        gender = "Male",
        origin = ModelsFactory.createOriginDomain(name = "Bird World"),
        location = ModelsFactory.createLocationDomain(name = "Planet Squanch")
    )

    private val summerDomain = ModelsFactory.createModelDomain(
        name = "Summer Smith",
        status = "Alive",
        species = "Human",
        gender = "Female",
        origin = ModelsFactory.createOriginDomain(name = "Earth (Replacement Dimension)"),
        location = ModelsFactory.createLocationDomain(name = "Earth (Replacement Dimension)")
    )

    private val nullCharacterDomain = ModelsFactory.createModelDomain(
        name = null,
        status = null,
        species = null,
        gender = null,
        origin = null,
        location = null
    )

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun TestScope.createViewModel(
        result: DataResult<List<ModelDomain>>
    ): CharsViewModel {
        coEvery { getCharactersUseCase.getData() } returns result
        val viewModel = CharsViewModel(getCharactersUseCase)
        backgroundScope.launch(testDispatcher) { viewModel.state.collect {} }
        return viewModel
    }

    private fun TestScope.createViewModel(
        models: List<ModelDomain>
    ): CharsViewModel = createViewModel(DataResult.Success(models))

    @Test
    fun `init calls getCharactersUseCase and updates state to Success`() = runTest {
        val viewModel = createViewModel(listOf(rickDomain, mortyDomain))

        val expectedState = UiState.Success(
            listOf(rickDomain, mortyDomain).map { domain ->
                ModelUI(
                    id = domain.id,
                    name = domain.name,
                    status = domain.status,
                    species = domain.species,
                    type = domain.type,
                    gender = domain.gender,
                    origin = domain.origin?.let { OriginUI(it.name, it.url) },
                    location = domain.location?.let { LocationUI(it.name, it.url) },
                    image = domain.image,
                    episode = domain.episode,
                    url = domain.url,
                    created = domain.created
                )
            }
        )

        assertEquals(expectedState, viewModel.unfilteredState.value)
        assertEquals(expectedState, viewModel.state.value)
        coVerify(exactly = 1) { getCharactersUseCase.getData() }
    }

    @Test
    fun `init calls getCharactersUseCase and updates state to Error when data fetch fails`() = runTest {
        val viewModel = createViewModel(DataResult.Error("Network failure"))

        val expectedState = UiState.Error("Network failure")

        assertEquals(expectedState, viewModel.unfilteredState.value)
        assertEquals(expectedState, viewModel.state.value)
    }

    @Test
    fun `searchByTextField updates searchField and filters characters by name case insensitively`() = runTest {
        val viewModel = createViewModel(listOf(rickDomain, mortyDomain, birdpersonDomain))

        viewModel.searchByTextField("rick")

        assertEquals("rick", viewModel.searchField.value)

        val successState = viewModel.state.value as UiState.Success
        assertEquals(1, successState.models.size)
        assertEquals("Rick Sanchez", successState.models.first().name)

        viewModel.searchByTextField("MORTY")
        val successStateMorty = viewModel.state.value as UiState.Success
        assertEquals(1, successStateMorty.models.size)
        assertEquals("Morty Smith", successStateMorty.models.first().name)

        assertEquals(3, (viewModel.unfilteredState.value as UiState.Success).models.size)
    }

    @Test
    fun `setStatusFilter filters characters by status`() = runTest {
        val viewModel = createViewModel(listOf(rickDomain, birdpersonDomain))

        viewModel.setStatusFilter("Dead")

        assertEquals("Dead", viewModel.selectedFilters.value["Status"])
        val successState = viewModel.state.value as UiState.Success
        assertEquals(1, successState.models.size)
        assertEquals("Birdperson", successState.models.first().name)
    }

    @Test
    fun `setGenderFilter filters characters by gender`() = runTest {
        val viewModel = createViewModel(listOf(rickDomain, summerDomain))

        viewModel.setGenderFilter("Female")

        assertEquals("Female", viewModel.selectedFilters.value["Gender"])
        val successState = viewModel.state.value as UiState.Success
        assertEquals(1, successState.models.size)
        assertEquals("Summer Smith", successState.models.first().name)
    }

    @Test
    fun `setSpeciesFilter filters characters by species`() = runTest {
        val viewModel = createViewModel(listOf(rickDomain, birdpersonDomain))

        viewModel.setSpeciesFilter("Birdperson")

        assertEquals("Birdperson", viewModel.selectedFilters.value["Species"])
        val successState = viewModel.state.value as UiState.Success
        assertEquals(1, successState.models.size)
        assertEquals("Birdperson", successState.models.first().name)
    }

    @Test
    fun `setOriginFilter filters characters by origin name`() = runTest {
        val viewModel = createViewModel(listOf(rickDomain, birdpersonDomain))

        viewModel.setOriginFilter("Bird World")

        assertEquals("Bird World", viewModel.selectedFilters.value["Origin"])
        val successState = viewModel.state.value as UiState.Success
        assertEquals(1, successState.models.size)
        assertEquals("Birdperson", successState.models.first().name)
    }

    @Test
    fun `setLocationFilter filters characters by location name`() = runTest {
        val viewModel = createViewModel(listOf(rickDomain, mortyDomain))

        viewModel.setLocationFilter("Citadel of Ricks")

        assertEquals("Citadel of Ricks", viewModel.selectedFilters.value["Location"])
        val successState = viewModel.state.value as UiState.Success
        assertEquals(1, successState.models.size)
        assertEquals("Rick Sanchez", successState.models.first().name)
    }

    @Test
    fun `clearFilters resets all filter values to null`() = runTest {
        val viewModel = createViewModel(listOf(rickDomain, birdpersonDomain))

        viewModel.setStatusFilter("Dead")
        viewModel.setGenderFilter("Male")
        viewModel.setSpeciesFilter("Birdperson")
        viewModel.setOriginFilter("Bird World")
        viewModel.setLocationFilter("Planet Squanch")

        viewModel.clearFilters()

        val filters = viewModel.selectedFilters.value
        assertTrue(filters.values.all { it == null })

        val successState = viewModel.state.value as UiState.Success
        assertEquals(2, successState.models.size)
    }

    @Test
    fun `onRefresh resets search, resets filters, and re-fetches data`() = runTest {
        val viewModel = createViewModel(listOf(rickDomain))

        viewModel.searchByTextField("rick")
        viewModel.setStatusFilter("Alive")

        viewModel.onRefresh()

        assertEquals("", viewModel.searchField.value)
        assertTrue(viewModel.selectedFilters.value.values.all { it == null })
        assertFalse(viewModel.isRefreshing.value)
        coVerify(exactly = 2) { getCharactersUseCase.getData() }
    }

    @Test
    fun `filters and search query work in combination`() = runTest {
        val viewModel = createViewModel(listOf(rickDomain, mortyDomain, summerDomain, birdpersonDomain))

        viewModel.searchByTextField("Smith")
        viewModel.setStatusFilter("Alive")
        viewModel.setGenderFilter("Female")
        viewModel.setSpeciesFilter("Human")

        val successState = viewModel.state.value as UiState.Success
        assertEquals(1, successState.models.size)
        assertEquals("Summer Smith", successState.models.first().name)
    }

    @Test
    fun `filtering handles characters with null properties safely`() = runTest {
        val viewModel = createViewModel(listOf(nullCharacterDomain, rickDomain))

        viewModel.searchByTextField("rick")
        viewModel.setStatusFilter("Alive")

        val successState = viewModel.state.value as UiState.Success
        assertEquals(1, successState.models.size)
        assertEquals("Rick Sanchez", successState.models.first().name)
    }
}
