package com.example.core.repository

import app.cash.turbine.test
import com.example.core.data.mapper.toDomain
import com.example.core.data.model.CategoryDto
import com.example.core.data.model.MenuShortDto
import com.example.core.data.model.RestaurantMenuDto
import com.example.core.data.repository.CategoryRepositoryImpl
import com.example.core.data.source.local.cache.CategoryCache
import com.example.core.data.source.remote.datasource.CategoryNetworkDataSource
import com.example.core.data.source.remote.network.Meta
import com.example.core.data.source.remote.network.TasstyResponse
import com.example.core.domain.model.Category
import com.example.core.domain.utils.RestaurantSearchFilter
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class CategoryRepositoryTest {

    private val remoteDataSource : CategoryNetworkDataSource = mockk()
    private val cache: CategoryCache = mockk(relaxed = true)

    private lateinit var repository: CategoryRepositoryImpl

    val mockMeta = Meta(200, "Success", "Success", null)
    val errorMeta = Meta(500, "error", "Internal Server Error", null)

    val mockCategories = listOf(
        CategoryDto(
            id = "CAT-001", name = "Category", imageUrl = ""
        )
    )

    val mockCategories2 = listOf(
        CategoryDto(
            id = "CAT-001", name = "Category", imageUrl = ""
        ),
        CategoryDto(
            id = "CAT-002", name = "Category", imageUrl = ""
        )
    )

    val mockRestaurantMenu = listOf(
        RestaurantMenuDto(
            id = "RES-001",
            name = "Rest",
            imageUrl = "",
            categories = listOf(),
            city = "",
            rank = 1,
            rating = 3.5,
            distance = 100,
            isOpen = false,
            closingTimeServer = "2026-04-21T13:00:00Z",
            menus = listOf(
                MenuShortDto(id="MEN-001", name = "Menu", imageUrl = "", maxQuantity = 10, stockLabel = "", stockStatus = "")
            )
        )
    )
    @Before
    fun setup() {
        repository = CategoryRepositoryImpl(remoteDataSource,cache)
    }

    @Test
    fun `getCategories - when cache empty - should fetch from remote` () = runTest {
        val expectedDomain = mockCategories.map { it.toDomain() }
        coEvery { cache.getWithMeta( "all_categories") } returns Pair(emptyList(), null)
        coEvery {remoteDataSource.getAllCategories() } returns TasstyResponse.Success(mockCategories, mockMeta)

        repository.getAllCategories(fetchFromRemote = false).test {
            assertEquals(TasstyResponse.Loading(), awaitItem())

            val remoteResult = awaitItem()
            assert(remoteResult is TasstyResponse.Success)

            val successResult = (remoteResult as TasstyResponse.Success).data
            assertEquals(expectedDomain, successResult)
            assertEquals(mockMeta, remoteResult.meta)

            coVerify(exactly = 1) { remoteDataSource.getAllCategories() }
            coVerify(exactly = 1){ cache.saveCategories( "all_categories", any()) }
            coVerify(exactly = 1){ cache.saveMeta( "all_categories",any()) }
            awaitComplete()
        }
    }

    @Test
    fun `getCategories - when emit cached exist and fetch true - should emit cache then fetch remote` () = runTest {
        val expectedDomainCache = mockCategories.map { it.toDomain() }
        val expectedDomainResult = mockCategories2.map { it.toDomain() }

        coEvery { cache.getWithMeta( "all_categories") } returns Pair(mockCategories, mockMeta)
        coEvery { remoteDataSource.getAllCategories() } returns TasstyResponse.Success(mockCategories2, mockMeta)

        repository.getAllCategories(fetchFromRemote = true).test {
            val firstEmission = awaitItem()
            assert(firstEmission is TasstyResponse.Success)
            assertEquals(expectedDomainCache, (firstEmission as TasstyResponse.Success).data)

            val secondEmission = awaitItem()
            assert(secondEmission is TasstyResponse.Loading)

            val thirdEmission = awaitItem()
            assert(thirdEmission is TasstyResponse.Success)
            assertEquals(expectedDomainResult, (thirdEmission as TasstyResponse.Success).data)

            awaitComplete()
            coVerify(exactly = 1) { remoteDataSource.getAllCategories() }
            coVerify(exactly = 1){ cache.saveCategories( "all_categories",any()) }
            coVerify(exactly = 1){ cache.saveMeta( "all_categories",any()) }

            awaitComplete()
        }
    }

    @Test
    fun `getCategories - when cache empty and remote error - should emit error` () = runTest {
        coEvery { cache.getWithMeta( "all_categories") } returns Pair(emptyList(), null)
        coEvery { remoteDataSource.getAllCategories() } returns TasstyResponse.Error(errorMeta)

        repository.getAllCategories(fetchFromRemote = false).test {
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem()
            assert(result is TasstyResponse.Error)
            assertEquals("Internal Server Error", (result as TasstyResponse.Error).meta.message)

            awaitComplete()
        }
    }

    @Test
    fun `getSearchByCategories - when success - should emit loading then success data`() = runTest {
        val catId = "CAT-001"
        val filter = RestaurantSearchFilter(keyword = "rest")
        val expectedDomain = mockRestaurantMenu.map { it.toDomain() }
        coEvery { remoteDataSource.searchRestaurantsByCategory(any(), any()) } returns
                TasstyResponse.Success(mockRestaurantMenu, mockMeta)

        repository.getSearchRestaurantsByCategory(catId,filter).test {
            assert(awaitItem() is TasstyResponse.Loading)
            val result = awaitItem() as TasstyResponse.Success
            assertEquals(expectedDomain, result.data)
            awaitComplete()
        }
    }

    @Test
    fun `getSearchByCategories - when error - should emit loading then error message`() = runTest {
        val catId = "CAT-001"
        val filter = RestaurantSearchFilter(keyword = "rest")
        coEvery { remoteDataSource.searchRestaurantsByCategory(any(), any()) } returns
                TasstyResponse.Error(mockMeta)

        repository.getSearchRestaurantsByCategory(catId,filter).test {
            assert(awaitItem() is TasstyResponse.Loading)
            val result = awaitItem() as TasstyResponse.Error
            assertEquals("Success", result.meta.message)
            awaitComplete()
        }
    }

}