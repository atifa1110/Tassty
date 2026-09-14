package com.example.core.repository

import app.cash.turbine.test
import com.example.core.data.mapper.toDomain
import com.example.core.data.model.RatingSummaryDto
import com.example.core.data.model.RestaurantReviewDto
import com.example.core.data.model.ReviewDto
import com.example.core.data.repository.ReviewRepositoryImpl
import com.example.core.data.source.remote.datasource.ReviewNetworkDataSource
import com.example.core.data.source.remote.network.Meta
import com.example.core.data.source.remote.network.TasstyResponse
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class ReviewRepositoryTest {

    private val dataSource: ReviewNetworkDataSource = mockk()
    private lateinit var repository: ReviewRepositoryImpl

    private val mockMeta = Meta(200, "success", "Success", null)
    private val errorMeta = Meta(500, "error", "Internal Server Error", null)

    private val mockReview = listOf(ReviewDto(
        id = "REV-001", orderId = "ORD-001", username = "Review" , userId = "USR-001",
        restaurantId = "REST-001", rating = 5, comment = "", createdAt = "2026-04-21T13:00:00Z",
        orderItems = ""
    ))

    private val mockDetailReview = RestaurantReviewDto(
        summary = RatingSummaryDto(averageRating = 4.0, 200, emptyList()),
        reviews = mockReview
    )

    val expectedDomain = mockReview.map { it.toDomain() }
    val expectedDetailDomain = mockDetailReview.toDomain()

    @Before
    fun setup() {
        repository = ReviewRepositoryImpl(dataSource)
    }

    @Test
    fun `createReviewRestaurant - when success - should emit loading then success message`() = runTest {
        val orderId = "ORD-1"
        coEvery { dataSource.createReviewRestaurant(any(), any()) } returns
                TasstyResponse.Success(Unit, mockMeta)

        repository.createReviewRestaurant(orderId, "RES-1", 5, "Good!").test {
            assert(awaitItem() is TasstyResponse.Loading)
            val result = awaitItem() as TasstyResponse.Success
            assertEquals("Success", result.data)
            awaitComplete()
        }
    }

    @Test
    fun `createReviewRestaurant - when error - should emit loading then error`() = runTest {
        coEvery { dataSource.createReviewRestaurant(any(), any()) } returns TasstyResponse.Error(errorMeta)

        repository.createReviewRestaurant("O1", "R1", 5, "").test {
            assert(awaitItem() is TasstyResponse.Loading)
            assert(awaitItem() is TasstyResponse.Error)
            awaitComplete()
        }
    }

    @Test
    fun `createReviewMenu - when success - should emit loading then success message`() = runTest {
        val orderId = "ORD-1"
        coEvery { dataSource.createReviewMenu(any(), any()) } returns
                TasstyResponse.Success(Unit, mockMeta)

        repository.createReviewMenu(orderItemId = orderId, rating = 5, tags = "", comment = "Good!").test {
            assert(awaitItem() is TasstyResponse.Loading)
            val result = awaitItem() as TasstyResponse.Success
            assertEquals("Success", result.data)
            awaitComplete()
        }
    }

    @Test
    fun `createReviewMenu - when error - should emit loading then error`() = runTest {
        val orderId = "ORD-1"
        coEvery { dataSource.createReviewMenu(any(), any()) } returns TasstyResponse.Error(errorMeta)

        repository.createReviewMenu(orderItemId = orderId, rating = 5, tags = "", comment = "Good!").test {
            assert(awaitItem() is TasstyResponse.Loading)
            assert(awaitItem() is TasstyResponse.Error)
            awaitComplete()
        }
    }

    @Test
    fun `getReview- when success - should emit loading then success data`() = runTest {
        val restId = "RES-1"
        coEvery { dataSource.getReview(restId) } returns TasstyResponse.Success( mockReview, meta = mockMeta)

        repository.getReview(restId).test {
            assert(awaitItem() is TasstyResponse.Loading)
            val result = awaitItem() as TasstyResponse.Success
            assertEquals(expectedDomain, result.data)
            assertEquals(1, result.data?.size)
            awaitComplete()
        }
    }

    @Test
    fun `getReview - when error - should emit loading then error message`() = runTest {
        val restId = "RES-1"
        coEvery { dataSource.getReview(restId) } returns TasstyResponse.Error( errorMeta)

        repository.getReview(restId).test {
            assert(awaitItem() is TasstyResponse.Loading)
            val result = awaitItem() as TasstyResponse.Error
            assertEquals("Internal Server Error", result.meta.message)
            awaitComplete()
        }
    }

    @Test
    fun `getReviewDetail - when success - should emit loading then success data`() = runTest {
        val restId = "RES-1"
        coEvery { dataSource.getReviewDetail(restId) } returns TasstyResponse.Success(
            mockDetailReview, meta = mockMeta)

        repository.getReviewDetail(restId).test {
            assert(awaitItem() is TasstyResponse.Loading)
            val result = awaitItem() as TasstyResponse.Success
            assertEquals(expectedDetailDomain,result.data)
            assertEquals(expectedDomain,result.data?.reviews)
            assertEquals(1, result.data?.reviews?.size)
            awaitComplete()
        }
    }

    @Test
    fun `getReviewDetail - when error - should emit loading then error message`() = runTest {
        val restId = "RES-1"
        coEvery { dataSource.getReviewDetail(restId) } returns TasstyResponse.Error( errorMeta)

        repository.getReviewDetail(restId).test {
            assert(awaitItem() is TasstyResponse.Loading)
            val result = awaitItem() as TasstyResponse.Error
            assertEquals("Internal Server Error", result.meta.message)
            awaitComplete()
        }
    }
}