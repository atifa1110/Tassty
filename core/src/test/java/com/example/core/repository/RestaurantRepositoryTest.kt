package com.example.core.repository

import app.cash.turbine.test
import com.example.core.data.mapper.toDomain
import com.example.core.data.model.RestaurantDto
import com.example.core.data.repository.RestaurantRepositoryImpl
import com.example.core.data.source.local.cache.RestaurantCache
import com.example.core.data.source.remote.datasource.RestaurantNetworkDataSource
import com.example.core.data.source.remote.network.Meta
import com.example.core.data.source.remote.network.TasstyResponse
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class RestaurantRepositoryTest {

    private val remoteDataSource: RestaurantNetworkDataSource = mockk()
    private val cache: RestaurantCache = mockk(relaxed = true)

    private lateinit var repository: RestaurantRepositoryImpl

    val mockMeta = Meta(200, "Success", "OK", null)
    val errorMeta = Meta(500, "error", "Internal Server Error", null)
    val mockDataDto = listOf(
        RestaurantDto(
            id = "RES-001", name = "Restaurant", imageUrl = "",
            categories = listOf("CAT-001","CAT-002"), city = "",
            fullAddress = "", longitude = 0.0, latitude = 0.0, rank = 1, rating = 4.0,
            totalReviews = 100, distance = 0, deliveryCost = 5000, deliveryTime = "",
            isOpen = true, closingTimeServer = ""
        )
    )

    @Before
    fun setup() {
        repository = RestaurantRepositoryImpl(remoteDataSource, cache)
    }

    @Test
    fun `getRecommendedRestaurants - when cache empty - should fetch from remote `() = runTest {
        val expectedDomain = mockDataDto.map { it.toDomain() }

        coEvery { cache.getWithMeta( "recommended_restaurants") } returns Pair(emptyList(), null)
        coEvery { remoteDataSource.getRecommendedRestaurants() } returns TasstyResponse.Success(mockDataDto, mockMeta)

        repository.getRecommendedRestaurants(fetchFromRemote = false).test {
            assertEquals(TasstyResponse.Loading(), awaitItem())

            val remoteResult = awaitItem()
            assert(remoteResult is TasstyResponse.Success)

            val successResult = (remoteResult as TasstyResponse.Success).data
            assertEquals(expectedDomain, successResult)
            assertEquals(mockMeta, remoteResult.meta)

            coVerify(exactly = 1) { remoteDataSource.getRecommendedRestaurants() }
            coVerify(exactly = 1){ cache.saveRestaurants( "recommended_restaurants",any()) }
            coVerify(exactly = 1){ cache.saveMeta( "recommended_restaurants",any()) }
            awaitComplete()
        }
    }

    @Test
    fun `getRecommendedRestaurants - when emit cached exist and fetch true - should emit cache then fetch remote`() = runTest {
        val mockDataDto2 = listOf(
            RestaurantDto(
                id = "RES-001", name = "Restaurant", imageUrl = "",
                categories = listOf("CAT-001","CAT-002"), city = "",
                fullAddress = "", longitude = 0.0, latitude = 0.0, rank = 1, rating = 4.0,
                totalReviews = 100, distance = 0, deliveryCost = 5000, deliveryTime = "",
                isOpen = true, closingTimeServer = ""
            ),
            RestaurantDto(
                id = "RES-002", name = "Restaurant2", imageUrl = "",
                categories = listOf("CAT-001","CAT-002"), city = "",
                fullAddress = "", longitude = 0.0, latitude = 0.0, rank = 1, rating = 4.0,
                totalReviews = 100, distance = 0, deliveryCost = 5000, deliveryTime = "",
                isOpen = true, closingTimeServer = ""
            )
        )
        val expectedDomainCache = mockDataDto.map { it.toDomain() }
        val expectedDomainResult = mockDataDto2.map { it.toDomain() }

        // Mock Cache behavior
        coEvery { cache.getWithMeta( "recommended_restaurants") } returns Pair(mockDataDto, mockMeta)
        coEvery { remoteDataSource.getRecommendedRestaurants() } returns TasstyResponse.Success(
            data = mockDataDto2, meta = mockMeta
        )

        // WHEN & THEN menggunakan Turbine
        repository.getRecommendedRestaurants(fetchFromRemote = true).test {
            // 1. Cek emisi pertama (dari Cache)
            val firstEmission = awaitItem()
            assert(firstEmission is TasstyResponse.Success)
            val successCache = (firstEmission as TasstyResponse.Success).data
            assertEquals(1, successCache?.size)
            assertEquals(expectedDomainCache, successCache)

            // 2. Cek emisi kedua (Loading karena fetchFromRemote = true)
            val secondEmission = awaitItem()
            assert(secondEmission is TasstyResponse.Loading)

            // 3. Cek emisi ketiga (Hasil dari Remote)
            val thirdEmission = awaitItem()
            assert(thirdEmission is TasstyResponse.Success)

            val successResult = (thirdEmission as TasstyResponse.Success).data
            assertEquals(2, successResult?.size)
            assertEquals(expectedDomainResult, successResult)

            // Pastikan data disimpan ke cache
            coVerify(exactly = 1) { remoteDataSource.getRecommendedRestaurants() }
            coVerify(exactly = 1){ cache.saveRestaurants( "recommended_restaurants",any()) }
            coVerify(exactly = 1){ cache.saveMeta( "recommended_restaurants",any()) }

            awaitComplete()
        }
    }

    @Test
    fun `getRecommendedRestaurants - when cache empty and remote error - should emit error`() = runTest {
        coEvery { cache.getWithMeta( "recommended_restaurants") } returns Pair(emptyList(), null)
        coEvery { remoteDataSource.getRecommendedRestaurants() } returns TasstyResponse.Error(errorMeta)

        repository.getRecommendedRestaurants(fetchFromRemote = false).test {
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem()
            assert(result is TasstyResponse.Error)
            assertEquals("Internal Server Error", (result as TasstyResponse.Error).meta.message)

            awaitComplete()
        }
    }

    @Test
    fun `getNearbyRestaurants - when cache empty - should fetch from remote `() = runTest {
        val expectedDomain = mockDataDto.map { it.toDomain() }

        coEvery { cache.getWithMeta("nearby_restaurants") } returns Pair(emptyList(), null)
        coEvery { remoteDataSource.getNearbyRestaurants() } returns TasstyResponse.Success(mockDataDto, mockMeta)

        repository.getNearbyRestaurants(fetchFromRemote = false).test {
            assertEquals(TasstyResponse.Loading(), awaitItem())

            val remoteResult = awaitItem()
            assert(remoteResult is TasstyResponse.Success)

            val successResult = (remoteResult as TasstyResponse.Success).data
            assertEquals(expectedDomain, successResult)
            assertEquals(mockMeta, remoteResult.meta)

            coVerify(exactly = 1) { remoteDataSource.getNearbyRestaurants() }
            coVerify(exactly = 1){ cache.saveRestaurants("nearby_restaurants",any()) }
            coVerify(exactly = 1){ cache.saveMeta("nearby_restaurants",any()) }
            awaitComplete()
        }
    }

    @Test
    fun `getNearbyRestaurants - when emit cached exist and fetch true - should emit cache then fetch remote`() = runTest {
        val mockDataDto2 = listOf(
            RestaurantDto(
                id = "RES-001", name = "Restaurant", imageUrl = "",
                categories = listOf("CAT-001","CAT-002"), city = "",
                fullAddress = "", longitude = 0.0, latitude = 0.0, rank = 1, rating = 4.0,
                totalReviews = 100, distance = 0, deliveryCost = 5000, deliveryTime = "",
                isOpen = true, closingTimeServer = ""
            ),
            RestaurantDto(
                id = "RES-002", name = "Restaurant2", imageUrl = "",
                categories = listOf("CAT-001","CAT-002"), city = "",
                fullAddress = "", longitude = 0.0, latitude = 0.0, rank = 1, rating = 4.0,
                totalReviews = 100, distance = 0, deliveryCost = 5000, deliveryTime = "",
                isOpen = true, closingTimeServer = ""
            )
        )
        val expectedDomainCache = mockDataDto.map { it.toDomain() }
        val expectedDomainResult = mockDataDto2.map { it.toDomain() }

        // Mock Cache behavior
        coEvery { cache.getWithMeta("nearby_restaurants") } returns Pair(mockDataDto, mockMeta)
        coEvery { remoteDataSource.getNearbyRestaurants() } returns TasstyResponse.Success(
            data = mockDataDto2, meta = mockMeta
        )

        // WHEN & THEN menggunakan Turbine
        repository.getNearbyRestaurants(fetchFromRemote = true).test {
            // 1. Cek emisi pertama (dari Cache)
            val firstEmission = awaitItem()
            assert(firstEmission is TasstyResponse.Success)
            val successCache = (firstEmission as TasstyResponse.Success).data
            assertEquals(1, successCache?.size)
            assertEquals(expectedDomainCache, successCache)

            // 2. Cek emisi kedua (Loading karena fetchFromRemote = true)
            val secondEmission = awaitItem()
            assert(secondEmission is TasstyResponse.Loading)

            // 3. Cek emisi ketiga (Hasil dari Remote)
            val thirdEmission = awaitItem()
            assert(thirdEmission is TasstyResponse.Success)

            val successResult = (thirdEmission as TasstyResponse.Success).data
            assertEquals(2, successResult?.size)
            assertEquals(expectedDomainResult, successResult)

            // Pastikan data disimpan ke cache
            coVerify(exactly = 1) { remoteDataSource.getNearbyRestaurants() }
            coVerify(exactly = 1){ cache.saveRestaurants("nearby_restaurants",any()) }
            coVerify(exactly = 1){ cache.saveMeta("nearby_restaurants",any()) }

            awaitComplete()
        }
    }

    @Test
    fun `getNearbyRestaurants - when cache empty and remote error - should emit error`() = runTest {
        coEvery { cache.getWithMeta("nearby_restaurants") } returns Pair(emptyList(), null)
        coEvery { remoteDataSource.getNearbyRestaurants() } returns TasstyResponse.Error(errorMeta)

        repository.getNearbyRestaurants(fetchFromRemote = false).test {
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem()
            assert(result is TasstyResponse.Error)
            assertEquals("Internal Server Error", (result as TasstyResponse.Error).meta.message)

            awaitComplete()
        }
    }

    @Test
    fun `getRecommendedCategoryRestaurants - when success - should emit loading then success data`() = runTest {
        val categoryId = "CAT-123"
        val expectedDomain = mockDataDto.map { it.toDomain() }
        coEvery { remoteDataSource.getRecommendedCategoryRestaurants(categoryId) } returns TasstyResponse.Success(mockDataDto, mockMeta)

        repository.getRecommendedCategoryRestaurants(categoryId).test {
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem()
            assert(result is TasstyResponse.Success)
            assertEquals(expectedDomain, (result as TasstyResponse.Success).data)

            awaitComplete()
        }
    }

    @Test
    fun `getRecommendedCategoryRestaurants - when failed - should emit loading then failed message`() = runTest {
        val categoryId = "CAT-123"
        coEvery { remoteDataSource.getRecommendedCategoryRestaurants(categoryId) } returns TasstyResponse.Error(errorMeta)

        repository.getRecommendedCategoryRestaurants(categoryId).test {
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem()
            assert(result is TasstyResponse.Error)
            assertEquals("Internal Server Error", (result as TasstyResponse.Error).meta.message)

            awaitComplete()
        }
    }
}