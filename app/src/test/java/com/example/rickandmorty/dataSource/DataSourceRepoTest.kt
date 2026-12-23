package com.example.rickandmorty.dataSource

import com.example.rickandmorty.ModelsFactory
import com.example.rickandmorty.common.DataResult
import com.example.rickandmorty.dataSource.local.LocalDataSource
import com.example.rickandmorty.dataSource.remote.RemoteDataSource
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class DataSourceRepoTest {

    private val localDataSource: LocalDataSource = mockk(relaxed = true)
    private val remoteDataSource: RemoteDataSource = mockk(relaxed = true)
    private val connectivityManager: ConnectivityManager = mockk()

    private lateinit var repo: DataSourceRepo

    private val modelEntity = ModelsFactory.createModelEntity(id = 1, name = "Rick Sanchez")
    private val characterDto = ModelsFactory.createModelDto(id = 2, name = "Morty Smith")

    @Before
    fun setUp() {
        repo = DataSourceRepo(localDataSource, remoteDataSource, connectivityManager)
    }

    @Test
    fun `getData returns local data when device is offline and local data is successful`() = runTest {
        every { connectivityManager.observeNetworkStatus } returns flowOf(false)
        coEvery { localDataSource.getData() } returns DataResult.Success(listOf(modelEntity))

        val result = repo.getData()

        val expectedDomainList = listOf(modelEntity).toDomain()
        assertEquals(DataResult.Success(expectedDomainList), result)

        coVerify(exactly = 1) { localDataSource.getData() }
        coVerify(exactly = 0) { remoteDataSource.getData() }
    }

    @Test
    fun `getData returns error when device is offline and local data fails`() = runTest {
        every { connectivityManager.observeNetworkStatus } returns flowOf(false)
        coEvery { localDataSource.getData() } returns DataResult.Error("Local DB failure")

        val result = repo.getData()

        assertEquals(DataResult.Error("Local DB failure"), result)

        coVerify(exactly = 1) { localDataSource.getData() }
        coVerify(exactly = 0) { remoteDataSource.getData() }
    }

    @Test
    fun `getData returns local data when device is online, local data exists and cache is clean`() = runTest {
        every { connectivityManager.observeNetworkStatus } returns flowOf(true)
        every { localDataSource.lastUpdate } returns System.currentTimeMillis()
        coEvery { localDataSource.getData() } returns DataResult.Success(listOf(modelEntity))

        val result = repo.getData()

        val expectedDomainList = listOf(modelEntity).toDomain()
        assertEquals(DataResult.Success(expectedDomainList), result)

        coVerify(exactly = 1) { localDataSource.getData() }
        coVerify(exactly = 0) { remoteDataSource.getData() }
    }

    @Test
    fun `getData fetches remote data when online and cache is dirty`() = runTest {
        every { connectivityManager.observeNetworkStatus } returns flowOf(true)
        // Set lastUpdate to 6 minutes ago so cache is dirty (> 5 min)
        every { localDataSource.lastUpdate } returns System.currentTimeMillis() - (6 * 60 * 1000)
        coEvery { localDataSource.getData() } returns DataResult.Success(listOf(modelEntity))
        coEvery { remoteDataSource.getData() } returns DataResult.Success(listOf(characterDto))

        val result = repo.getData()

        val expectedDomainList = listOf(characterDto).toDomain()
        assertEquals(DataResult.Success(expectedDomainList), result)

        coVerify(exactly = 1) { remoteDataSource.getData() }
        coVerify(timeout = 1000) { localDataSource.saveAll(DataResult.Success(expectedDomainList.toEntity())) }
    }

    @Test
    fun `getData fetches remote data when online and local data is empty`() = runTest {
        every { connectivityManager.observeNetworkStatus } returns flowOf(true)
        every { localDataSource.lastUpdate } returns System.currentTimeMillis()
        coEvery { localDataSource.getData() } returns DataResult.Success(emptyList())
        coEvery { remoteDataSource.getData() } returns DataResult.Success(listOf(characterDto))

        val result = repo.getData()

        val expectedDomainList = listOf(characterDto).toDomain()
        assertEquals(DataResult.Success(expectedDomainList), result)

        coVerify(exactly = 1) { remoteDataSource.getData() }
        coVerify(timeout = 1000) { localDataSource.saveAll(DataResult.Success(expectedDomainList.toEntity())) }
    }

    @Test
    fun `getData returns error when online, cache dirty, and remote data fails`() = runTest {
        every { connectivityManager.observeNetworkStatus } returns flowOf(true)
        every { localDataSource.lastUpdate } returns 0L
        coEvery { localDataSource.getData() } returns DataResult.Success(emptyList())
        coEvery { remoteDataSource.getData() } returns DataResult.Error("Remote API Error")

        val result = repo.getData()

        assertEquals(DataResult.Error("Remote API Error"), result)

        coVerify(exactly = 1) { remoteDataSource.getData() }
        coVerify(exactly = 0) { localDataSource.saveAll(any()) }
    }

    @Test
    fun `checkCacheDirty marks cache clean when updated recently and dirty when expired`() = runTest {
        every { connectivityManager.observeNetworkStatus } returns flowOf(true)
        coEvery { localDataSource.getData() } returns DataResult.Success(listOf(modelEntity))
        coEvery { remoteDataSource.getData() } returns DataResult.Success(listOf(characterDto))

        // 1. Clean cache (< 5 min old)
        every { localDataSource.lastUpdate } returns System.currentTimeMillis()
        repo.getData() // checkCacheDirty() is invoked internally
        coVerify(exactly = 0) { remoteDataSource.getData() }

        // 2. Expired cache (6 min old)
        every { localDataSource.lastUpdate } returns System.currentTimeMillis() - (6 * 60 * 1000)
        repo.getData() // checkCacheDirty() marks cache dirty and triggers remote call
        coVerify(exactly = 1) { remoteDataSource.getData() }
    }

    @Test
    fun `rewriteLocalStorage calls localDataSource saveAll with mapped entities`() = runTest {
        val domainList = listOf(
            ModelsFactory.createModelDomain(id = 10, name = "Summer Smith")
        )

        repo.rewriteLocalStorage(DataResult.Success(domainList))

        coVerify(exactly = 1) {
            localDataSource.saveAll(DataResult.Success(domainList.toEntity()))
        }
    }
}
