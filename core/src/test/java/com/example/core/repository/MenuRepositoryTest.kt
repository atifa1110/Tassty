package com.example.core.repository

import app.cash.turbine.test
import com.example.core.data.mapper.toDomain
import com.example.core.data.model.MenuDto
import com.example.core.data.model.RestaurantShortDto
import com.example.core.data.repository.MenuRepositoryImpl
import com.example.core.data.source.local.cache.MenuCache
import com.example.core.data.source.local.datasource.CleanDataSource
import com.example.core.data.source.remote.datasource.MenuNetworkDataSource
import com.example.core.data.source.remote.network.Meta
import com.example.core.data.source.remote.network.TasstyResponse
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class MenuRepositoryTest {
    private val remoteDataSource: MenuNetworkDataSource = mockk()
    private val cache: MenuCache = mockk(relaxed = true)
    private val cleanDataSource: CleanDataSource = mockk(relaxed = true)

    private lateinit var repository: MenuRepositoryImpl

    val mockMeta = Meta(200, "Success", "OK", null)

    val errorMeta = Meta(500, "error", "Internal Server Error", null)
    val mockMenuDto = listOf(
        MenuDto(
            id="MEN-001", name = "Menu", imageUrl = "", description = "", price = 0, soldCount = 0,
            rank = 1, customizable = true,isAvailable = true, maxQuantity = 0, stockStatus = "", stockLabel = "",
            restaurant = RestaurantShortDto("RES-001", name = "Restaurant")
        )
    )
    val mockMenuDto2 = listOf(
        MenuDto(
            id="MEN-001", name = "Menu", imageUrl = "", description = "", price = 0, soldCount = 0,
            rank = 1, customizable = true,isAvailable = true, maxQuantity = 0, stockStatus = "", stockLabel = "",
            restaurant = RestaurantShortDto("RES-001", name = "Restaurant")
        ),
        MenuDto(
            id="MEN-002", name = "Menu2", imageUrl = "", description = "", price = 0, soldCount = 0,
            rank = 1, customizable = true,isAvailable = true, maxQuantity = 0, stockStatus = "", stockLabel = "",
            restaurant = RestaurantShortDto("RES-002", name = "Restaurant")
        )
    )

    @Before
    fun setup() {
        repository = MenuRepositoryImpl(cache,cleanDataSource,remoteDataSource)
    }

    @Test
    fun `getRecommendedMenus - when cache empty - should fetch from remote `() = runTest {
        val expectedDomain = mockMenuDto.map { it.toDomain() }

        coEvery { cache.getWithMeta( "recommended_menus") } returns Pair(emptyList(), null)
        coEvery { remoteDataSource.getRecommendedMenus() } returns TasstyResponse.Success(mockMenuDto, mockMeta)

        repository.getRecommendedMenus(fetchFromRemote = false).test {
            assertEquals(TasstyResponse.Loading(), awaitItem())

            val remoteResult = awaitItem()
            assert(remoteResult is TasstyResponse.Success)

            val successResult = (remoteResult as TasstyResponse.Success).data
            assertEquals(expectedDomain, successResult)
            assertEquals(mockMeta, remoteResult.meta)

            coVerify(exactly = 1) { remoteDataSource.getRecommendedMenus() }
            coVerify(exactly = 1){ cache.saveMenus( "recommended_menus",any()) }
            coVerify(exactly = 1){ cache.saveMeta( "recommended_menus",any()) }
            awaitComplete()
        }
    }

    @Test
    fun `getRecommendedMenus - when emit cached exist and fetch true - should emit cache then fetch remote`() = runTest {
        val expectedDomainCache = mockMenuDto.map { it.toDomain() }
        val expectedDomainResult = mockMenuDto2.map { it.toDomain() }

        // Mock Cache behavior
        coEvery { cache.getWithMeta( "recommended_menus") } returns Pair(mockMenuDto, mockMeta)
        coEvery { remoteDataSource.getRecommendedMenus() } returns TasstyResponse.Success(
            data = mockMenuDto2, meta = mockMeta
        )

        repository.getRecommendedMenus(fetchFromRemote = true).test {
            val firstEmission = awaitItem()
            assert(firstEmission is TasstyResponse.Success)
            val successCache = (firstEmission as TasstyResponse.Success).data
            assertEquals(1, successCache?.size)
            assertEquals(expectedDomainCache, successCache)

            val secondEmission = awaitItem()
            assert(secondEmission is TasstyResponse.Loading)

            val thirdEmission = awaitItem()
            assert(thirdEmission is TasstyResponse.Success)

            val successResult = (thirdEmission as TasstyResponse.Success).data
            assertEquals(2, successResult?.size)
            assertEquals(expectedDomainResult, successResult)

            coVerify(exactly = 1) { remoteDataSource.getRecommendedMenus() }
            coVerify(exactly = 1){ cache.saveMenus( "recommended_menus",any()) }
            coVerify(exactly = 1){ cache.saveMeta( "recommended_menus",any()) }

            awaitComplete()
        }
    }

    @Test
    fun `getRecommendedMenus - when cache empty and remote error - should emit error`() = runTest {
        coEvery { cache.getWithMeta( "recommended_menus") } returns Pair(emptyList(), null)
        coEvery { remoteDataSource.getRecommendedMenus() } returns TasstyResponse.Error(errorMeta)

        repository.getRecommendedMenus(fetchFromRemote = false).test {
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem()
            assert(result is TasstyResponse.Error)
            assertEquals("Internal Server Error", (result as TasstyResponse.Error).meta.message)

            awaitComplete()
        }
    }

    @Test
    fun `getSuggestedMenus - when cache empty - should fetch from remote `() = runTest {
        val expectedDomain = mockMenuDto.map { it.toDomain() }

        coEvery { cache.getWithMeta( "suggested_menus") } returns Pair(emptyList(), null)
        coEvery { remoteDataSource.getSuggestedMenus() } returns TasstyResponse.Success(mockMenuDto, mockMeta)

        repository.getSuggestedMenus(fetchFromRemote = false).test {
            assertEquals(TasstyResponse.Loading(), awaitItem())

            val remoteResult = awaitItem()
            assert(remoteResult is TasstyResponse.Success)

            val successResult = (remoteResult as TasstyResponse.Success).data
            assertEquals(expectedDomain, successResult)
            assertEquals(mockMeta, remoteResult.meta)

            coVerify(exactly = 1) { remoteDataSource.getSuggestedMenus() }
            coVerify(exactly = 1){ cache.saveMenus( "suggested_menus",any()) }
            coVerify(exactly = 1){ cache.saveMeta( "suggested_menus",any()) }
            awaitComplete()
        }
    }

    @Test
    fun `getSuggestedMenus - when emit cached exist and fetch true - should emit cache then fetch remote`() = runTest {
        val expectedDomainCache = mockMenuDto.map { it.toDomain() }
        val expectedDomainResult = mockMenuDto2.map { it.toDomain() }

        coEvery { cache.getWithMeta( "suggested_menus") } returns Pair(mockMenuDto, mockMeta)
        coEvery { remoteDataSource.getSuggestedMenus() } returns TasstyResponse.Success(
            data = mockMenuDto2, meta = mockMeta
        )

        repository.getSuggestedMenus(fetchFromRemote = true).test {
            val firstEmission = awaitItem()
            assert(firstEmission is TasstyResponse.Success)
            val successCache = (firstEmission as TasstyResponse.Success).data
            assertEquals(1, successCache?.size)
            assertEquals(expectedDomainCache, successCache)

            val secondEmission = awaitItem()
            assert(secondEmission is TasstyResponse.Loading)

            val thirdEmission = awaitItem()
            assert(thirdEmission is TasstyResponse.Success)

            val successResult = (thirdEmission as TasstyResponse.Success).data
            assertEquals(2, successResult?.size)
            assertEquals(expectedDomainResult, successResult)

            coVerify(exactly = 1) { remoteDataSource.getSuggestedMenus() }
            coVerify(exactly = 1){ cache.saveMenus( "suggested_menus",any()) }
            coVerify(exactly = 1){ cache.saveMeta( "suggested_menus",any()) }

            awaitComplete()
        }
    }

    @Test
    fun `getSuggestedMenus - when cache empty and remote error - should emit error`() = runTest {
        coEvery { cache.getWithMeta( "suggested_menus") } returns Pair(emptyList(), null)
        coEvery { remoteDataSource.getSuggestedMenus() } returns TasstyResponse.Error(errorMeta)

        repository.getSuggestedMenus(fetchFromRemote = false).test {
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem()
            assert(result is TasstyResponse.Error)
            assertEquals("Internal Server Error", (result as TasstyResponse.Error).meta.message)

            awaitComplete()
        }
    }

    @Test
    fun `runDatabaseMaintenance should call cleanupOrphanedData once`() = runTest {
        repository.runDatabaseMaintenance()
        coVerify(exactly = 1) { cleanDataSource.cleanupOrphanedData() }
    }
}
