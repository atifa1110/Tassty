package com.example.core.repository

import app.cash.turbine.test
import com.example.core.data.mapper.toDomain
import com.example.core.data.model.CardUserDto
import com.example.core.data.model.ChatChannelResponse
import com.example.core.data.model.DetailOrderDto
import com.example.core.data.model.DriverDto
import com.example.core.data.model.OrderData
import com.example.core.data.model.OrderDto
import com.example.core.data.model.OrderItemDto
import com.example.core.data.model.PaymentChannelDto
import com.example.core.data.model.PaymentDto
import com.example.core.data.model.RestaurantDto
import com.example.core.data.model.RouteDto
import com.example.core.data.model.RouteUpdatePayload
import com.example.core.data.model.UserAddressDto
import com.example.core.data.repository.OrderRepositoryImpl
import com.example.core.data.source.remote.datasource.OrderNetworkDataSource
import com.example.core.data.source.remote.network.Meta
import com.example.core.data.source.remote.network.TasstyResponse
import com.example.core.data.source.remote.request.OrderRequest
import com.example.core.data.source.remote.request.PaymentRequest
import com.example.core.domain.model.Driver
import com.example.core.ui.model.OrderStatus
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import junit.framework.Assert.assertEquals
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.test.runTest
import org.junit.Assert
import org.junit.Before
import org.junit.Test

class OrderRepositoryTest {

    private val dataSource: OrderNetworkDataSource = mockk()
    private lateinit var repository: OrderRepositoryImpl

    val mockMeta = Meta(200, "Success", "OK", null)
    val errorMeta = Meta(500, "error", "Internal Server Error", null)

    val paymentChannel = listOf(
        PaymentChannelDto(
            businessId = "BUSS-001",
            channelCode = "CHAN-001",
            channelCategory = "",
            name = "Channel",
            currency = "",
            isEnabled = true
        )
    )

    val orderDto = listOf(
        OrderDto(
            id = "ORD-001",
            orderNumber = "T-1234242",
            restaurantImage = "",
            restaurantName = "REST-001",
            createdAt = "2026-04-21T13:00:00",
            status = "",
            finalAmount = 100000,
            queueNumber = 10
        )
    )

    val paymentDto =
        PaymentDto(
            invoiceId = "INV-001",
            status = "status",
            receiptUrl = "url"
    )

    val detailOrderDto = DetailOrderDto(
        id = "ORD-001",
        orderNumber = "T-132324",
        userId = "USER-001",
        status = "status",
        totalPrice = 10000,
        deliveryFee = 20000,
        discount = 10,
        finalAmount = 2000,
        paymentStatus = "Success",
        createdAt = "2026-04-21T13:00:00",
        queueNumber = 2,
        driver = DriverDto(id = "Driver-001", name = "driver", rating = 4.0, profileImage = ""),
        restaurant = RestaurantDto(),
        userAddress = UserAddressDto(id = "USER-001", userId = "USER-001",
            fullAddress = "", latitude = 0.0, longitude = 0.0
            ),
        orderItems = listOf(
            OrderItemDto(
                id = "ORD-001",
                menuName = "",
                quantity = 10,
                price = 10000,
                imageUrl = ""
            )
        ),
        cardPayment = CardUserDto(
            id = "CARD-001"
        )
    )

    val routeDto = RouteDto(
        distance = "",
        duration = "",
        polylinePoints = "",
        status = "PENDING"
    )

    @Before
    fun setUp() {
        repository = OrderRepositoryImpl(dataSource)
    }

    @Test
    fun `getPaymentChannel - when success - should emit loading then success data`() = runTest {
        val expectedDomain = paymentChannel.map { it.toDomain() }
        coEvery { dataSource.getPaymentChannel()} returns
                TasstyResponse.Success(paymentChannel, mockMeta)

        repository.getPaymentChannel().test {
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem()
            assert(result is TasstyResponse.Success)
            Assert.assertEquals(expectedDomain, (result as TasstyResponse.Success).data)

            awaitComplete()
        }
    }

    @Test
    fun `getPaymentChannel - when failed - should emit loading then failed message`() = runTest {
        coEvery { dataSource.getPaymentChannel() } returns TasstyResponse.Error(errorMeta)

        repository.getPaymentChannel().test{
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem()
            assert(result is TasstyResponse.Error)
            Assert.assertEquals(
                "Internal Server Error",
                (result as TasstyResponse.Error).meta.message
            )

            awaitComplete()
        }
    }

    @Test
    fun `createOrder should emit Loading then Success`() = runTest {
        val data = OrderData("ORD-001")
        val request = OrderRequest(restaurantId = "RES-001",
            voucherId = "VOC-001", addressId = "ADD-001", totalOrder = 100000, items = listOf())
        val mockResponse = TasstyResponse.Success(data, mockMeta)

        coEvery { dataSource.createOrder(request) } returns mockResponse

        repository.createOrder(request).test {
            assert(awaitItem() is TasstyResponse.Loading)
            val success = awaitItem() as TasstyResponse.Success
            assertEquals("ORD-001", success.data)
            awaitComplete()
        }
    }

    @Test
    fun `createOrder should emit Loading then Error`() = runTest {
        val request = OrderRequest(restaurantId = "RES-001",
            voucherId = "VOC-001", addressId = "ADD-001", totalOrder = 100000, items = listOf())
        val mockResponse = TasstyResponse.Error(errorMeta)

        coEvery { dataSource.createOrder(request) } returns mockResponse

        repository.createOrder(request).test {
            assert(awaitItem() is TasstyResponse.Loading)
            val secondItem = awaitItem()
            assert(secondItem is TasstyResponse.Error)
            assertEquals("Internal Server Error", (secondItem as TasstyResponse.Error).meta.message)

            awaitComplete()
        }
    }

    @Test
    fun `getUserOrder - when success - should emit loading then success data`() = runTest {
        val expectedDomain = orderDto.map { it.toDomain() }
        coEvery { dataSource.getUserOrder()} returns
                TasstyResponse.Success(orderDto, mockMeta)

        repository.getUserOrder().test {
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem()
            assert(result is TasstyResponse.Success)
            Assert.assertEquals(expectedDomain, (result as TasstyResponse.Success).data)

            awaitComplete()
        }
    }

    @Test
    fun `getUserOrder - when failed - should emit loading then failed message`() = runTest {
        coEvery { dataSource.getUserOrder() } returns TasstyResponse.Error(errorMeta)

        repository.getUserOrder().test{
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem()
            assert(result is TasstyResponse.Error)
            Assert.assertEquals(
                "Internal Server Error",
                (result as TasstyResponse.Error).meta.message
            )

            awaitComplete()
        }
    }

    @Test
    fun `paymentStripe - when success - should emit loading then success data`() = runTest {
        val request = PaymentRequest("stripeId")
        coEvery { dataSource.paymentStripe("ORD-001",request) } returns
                TasstyResponse.Success(paymentDto, mockMeta)

        repository.paymentStripe("ORD-001","stripeId").test {
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem()
            assert(result is TasstyResponse.Success)
            Assert.assertEquals(paymentDto.receiptUrl, (result as TasstyResponse.Success).data)

            awaitComplete()
        }
    }

    @Test
    fun `paymentStripe - when failed - should emit loading then failed message`() = runTest {
        val request = PaymentRequest("stripeId")
        coEvery { dataSource.paymentStripe("ORD-001",request) } returns TasstyResponse.Error(errorMeta)

        repository.paymentStripe("ORD-001","stripeId").test{
            assert(awaitItem() is TasstyResponse.Loading)

            val result = awaitItem()
            assert(result is TasstyResponse.Error)
            assertEquals(
                "Internal Server Error",
                (result as TasstyResponse.Error).meta.message
            )

            awaitComplete()
        }
    }

    @Test
    fun `getDetailOrder should emit loading then success when data source returns success`() = runTest {
        val orderId = "ORD123"

        val firstDto = detailOrderDto.copy(status = "PENDING")
        val firstResponse = TasstyResponse.Success(firstDto, mockMeta)

        val secondDto = detailOrderDto.copy(status = "COMPLETED")
        val secondResponse = TasstyResponse.Success(secondDto, mockMeta)

        coEvery { dataSource.getDetailOrder(orderId) } returns firstResponse andThen secondResponse

        repository.getDetailOrder(orderId).test {
            assertEquals(TasstyResponse.Loading(), awaitItem())
            val initialData = awaitItem() as TasstyResponse.Success
            assertEquals("PENDING", initialData.data?.status)

            repository.triggerOrderUpdate(orderId)

            assertEquals(TasstyResponse.Loading(), awaitItem())
            val refreshedData = awaitItem() as TasstyResponse.Success
            assertEquals("COMPLETED", refreshedData.data?.status)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `getDetailOrder should emit loading then error when data source returns error`() = runTest {
        val orderId = "ORD123"
        val mockErrorResponse = TasstyResponse.Error(errorMeta)

        coEvery { dataSource.getDetailOrder(orderId) } returns mockErrorResponse

        repository.getDetailOrder(orderId).test {
            assertEquals(TasstyResponse.Loading(), awaitItem())

            val result = awaitItem()
            assert(result is TasstyResponse.Error)
            assertEquals(
                "Internal Server Error",
                (result as TasstyResponse.Error).meta.message
            )
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `getDetailOrder should emit error when refresh fails after initial success`() = runTest {
        val orderId = "ORD123"

        val successResponse = TasstyResponse.Success(detailOrderDto, mockMeta)
        val errorResponse = TasstyResponse.Error(mockMeta)

        coEvery { dataSource.getDetailOrder(orderId) } returns successResponse andThen errorResponse

        repository.getDetailOrder(orderId).test {
            awaitItem()
            awaitItem()

            repository.triggerOrderUpdate(orderId)

            assertEquals(TasstyResponse.Loading(), awaitItem())
            val result = awaitItem()
            assert(result is TasstyResponse.Error)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `getDetailRoute should emit loading then success when data source returns success`() = runTest {
        val orderId = "ORD123"

        val firstDto = routeDto.copy(status = "PENDING")
        val firstResponse = TasstyResponse.Success(firstDto, mockMeta)

        val secondDto = routeDto.copy(status = "COMPLETED")
        val secondResponse = TasstyResponse.Success(secondDto, mockMeta)

        coEvery { dataSource.getDetailRoute(orderId) } returns firstResponse andThen secondResponse

        repository.getDetailRoute(orderId).test {
            assertEquals(TasstyResponse.Loading(), awaitItem())
            val initialData = awaitItem() as TasstyResponse.Success
            assertEquals("PENDING", initialData.data?.status)

            repository.triggerOrderUpdate(orderId)

            assertEquals(TasstyResponse.Loading(), awaitItem())
            val refreshedData = awaitItem() as TasstyResponse.Success
            assertEquals("COMPLETED", refreshedData.data?.status)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `getDetailRoute should emit loading then error when data source returns error`() = runTest {
        val orderId = "ORD123"
        val mockErrorResponse = TasstyResponse.Error(errorMeta)

        coEvery { dataSource.getDetailRoute(orderId) } returns mockErrorResponse

        repository.getDetailRoute(orderId).test {
            assertEquals(TasstyResponse.Loading(), awaitItem())

            val result = awaitItem()
            assert(result is TasstyResponse.Error)
            assertEquals(
                "Internal Server Error",
                (result as TasstyResponse.Error).meta.message
            )
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `getDetailRoute should emit error when refresh fails after initial success`() = runTest {
        val orderId = "ORD123"

        val successResponse = TasstyResponse.Success(routeDto, mockMeta)
        val errorResponse = TasstyResponse.Error(mockMeta)

        coEvery { dataSource.getDetailRoute(orderId) } returns successResponse andThen errorResponse

        repository.getDetailRoute(orderId).test {
            awaitItem()
            awaitItem()

            repository.triggerOrderUpdate(orderId)

            assertEquals(TasstyResponse.Loading(), awaitItem())
            val result = awaitItem()
            assert(result is TasstyResponse.Error)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `trackDriverLocation should emit initial payload and then data from stream`() = runTest {
        val orderId = "ORD123"

        val streamData = flow {
            emit(RouteUpdatePayload(currentStepIndex = 1, isSimulated = true))
            emit(RouteUpdatePayload(currentStepIndex = 2, isSimulated = true))
        }

        coEvery { dataSource.getDriverLocationStream(orderId) } returns streamData

        repository.trackDriverLocation(orderId).test {
            // Cek emisi pertama dari .onStart
            val initial = awaitItem()
            assertEquals(0, initial.currentStepIndex)
            assertEquals(false, initial.isSimulated)

            // Cek emisi kedua (dari stream)
            val second = awaitItem()
            assertEquals(1, second.currentStepIndex)
            assertEquals(true, second.isSimulated)

            // Cek emisi ketiga (dari stream)
            val third = awaitItem()
            assertEquals(2, third.currentStepIndex)

            awaitComplete()
        }
    }

    @Test
    fun `trackDriverLocation should emit initial and then catch error from stream`() = runTest {
        val orderId = "ORD123"

        val errorStream = flow {
            emit(RouteUpdatePayload(currentStepIndex = 1, isSimulated = true))
            throw RuntimeException("Connection Lost")
        }

        coEvery { dataSource.getDriverLocationStream(orderId) } returns errorStream

        repository.trackDriverLocation(orderId).test {
            // Tetap dapat data onStart
            awaitItem()

            // Dapat data pertama dari stream
            awaitItem()

            // Pastikan error tertangkap
            val error = awaitError()
            assert(error is RuntimeException)
            assertEquals("Connection Lost", error.message)
        }
    }

    @Test
    fun `getOrderSummary should emit loading then success`() = runTest {
        val orderId = "ORD123"
        val mockDto = orderDto[0].copy(id = orderId, status = "PENDING")
        val mockResponse = TasstyResponse.Success(mockDto, mockMeta)

        coEvery { dataSource.getOrderSummary(orderId) } returns mockResponse

        repository.getOrderSummary(orderId).test {
            // Cek Loading
            assertEquals(TasstyResponse.Loading(), awaitItem())

            // Cek Success
            val result = awaitItem() as TasstyResponse.Success
            assertEquals(OrderStatus.PENDING, result.data?.status)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `getOrderSummary should NOT emit duplicate status`() = runTest {
        val orderId = "ORD123"
        val mockDto = orderDto[0].copy(status = "PENDING")

        coEvery { dataSource.getOrderSummary(orderId) } returns TasstyResponse.Success(mockDto, mockMeta)

        repository.getOrderSummary(orderId).test {
            awaitItem() // Skip Loading awal
            awaitItem() // Skip Success (PENDING) awal

            repository.triggerOrderUpdate(orderId)

            expectNoEvents()

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `getOrderSummary should emit new status when changed`() = runTest {
        val orderId = "ORD123"
        val pendingDto = orderDto[0].copy(status = "PENDING")
        val preparingDto = orderDto[0].copy(status = "PREPARING")

        coEvery { dataSource.getOrderSummary(orderId) } returns
                TasstyResponse.Success(pendingDto,mockMeta) andThen
                TasstyResponse.Success(preparingDto,mockMeta)

        repository.getOrderSummary(orderId).test {
            awaitItem() // Loading awal
            val firstSuccess = awaitItem() as TasstyResponse.Success
            assertEquals(OrderStatus.PENDING, firstSuccess.data?.status)

            // Trigger refresh
            repository.triggerOrderUpdate(orderId)

            assertEquals(TasstyResponse.Loading(), awaitItem())
            val secondSuccess = awaitItem() as TasstyResponse.Success
            assertEquals(OrderStatus.PREPARING, secondSuccess.data?.status)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `getOrderSummary should emit error when data source fails`() = runTest {
        val orderId = "ORD123"
        coEvery { dataSource.getOrderSummary(orderId) } returns TasstyResponse.Error(errorMeta)

        repository.getOrderSummary(orderId).test {
            awaitItem()
            val result = awaitItem()
            assert(result is TasstyResponse.Error)
            assertEquals("Internal Server Error", (result as TasstyResponse.Error).meta.message)

            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `createChatChannel should emit Loading then Success when dataSource returns Success`() = runTest {
        val orderId = "ORDER-123"
        val chatChannel = ChatChannelResponse(
            channel = "channel_abc_789"
        )
        val expectedChannelId = "channel_abc_789"
        val mockResponse = TasstyResponse.Success(
            data = chatChannel,
            meta = mockMeta
        )

        coEvery {
            dataSource.createChatChannel(any())
        } returns mockResponse

        repository.createChatChannel(orderId).test {
            // Cek emisi pertama: Harusnya Loading
            val firstItem = awaitItem()
            assert(firstItem is TasstyResponse.Loading)

            // Cek emisi kedua: Harusnya Success dengan channelId yang benar
            val secondItem = awaitItem()
            assert(secondItem is TasstyResponse.Success)
            assertEquals(expectedChannelId, (secondItem as TasstyResponse.Success).data)

            awaitComplete()
        }
    }

    @Test
    fun `createChatChannel should emit Loading then Error when dataSource returns Error`() = runTest {
        val orderId = "ORDER-123"
        val mockResponse = TasstyResponse.Error(meta = errorMeta)

        coEvery { dataSource.createChatChannel(any()) } returns mockResponse
        repository.createChatChannel(orderId).test {
            assert(awaitItem() is TasstyResponse.Loading)

            val secondItem = awaitItem()
            assert(secondItem is TasstyResponse.Error)
            assertEquals("Internal Server Error", (secondItem as TasstyResponse.Error).meta.message)

            awaitComplete()
        }
    }
}