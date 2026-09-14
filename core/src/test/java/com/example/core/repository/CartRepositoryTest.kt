package com.example.core.repository

import app.cash.turbine.test
import com.example.core.data.repository.CartRepositoryImpl
import com.example.core.data.source.local.database.entity.CartEntity
import com.example.core.data.source.local.database.entity.MenuEntity
import com.example.core.data.source.local.database.entity.RestaurantEntity
import com.example.core.data.source.local.database.model.CartWithMenuAndRestaurant
import com.example.core.data.source.local.datasource.CartDataSource
import com.example.core.domain.model.CartGroup
import com.example.core.domain.model.Menu
import com.example.core.domain.model.Restaurant
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class CartRepositoryTest {

    private val dataSource: CartDataSource = mockk(relaxed = true)
    private lateinit var repository: CartRepositoryImpl

    private val mockEntity = CartEntity(cartId = "CAR-001",menuId ="M1", restaurantId = "RES-001",
        quantity = 1, price = 10000, optionIds = listOf(), options = "", notes = "", isHidden = false)

    private val mockMenuEntity = MenuEntity(id ="M1", restaurantId = "RES-001",
        description = "", price = 10000, imageUrl = "", name = "Rest", customizable = true)

    private val mockCartMenuEntity = CartWithMenuAndRestaurant(
        restaurant = RestaurantEntity(
            id = "RES-001", name = "Rest", rating = 4.0, city = "", deliveryCost = 10000
        ),
        cart = mockEntity,
        menu = mockMenuEntity
    )

    @Before
    fun setup() {
        repository = CartRepositoryImpl(dataSource)
    }

    @Test
    fun `addToCart - when valid data provided - should delegate to dataSource with mapped entities`() = runTest {
        val menu = mockk<Menu>(relaxed = true)
        val restaurant = mockk<Restaurant>(relaxed = true)

        repository.addToCart(menu, restaurant, 1, 1000, "",
            emptyList(), "")

        coVerify(exactly = 1) { dataSource.addToCart(any(), any(), any(), any(), any(), any(), any()) }
    }

    @Test
    fun `removeCartById - when called - should call dataSource removeCartItem`() = runTest {
        val cartId = "C1"
        repository.removeCartById(cartId)
        coVerify(exactly = 1) { dataSource.removeCartItem(cartId) }
    }

    @Test
    fun `removeCartsByIds - when called - should call dataSource removeCartsByIds`() = runTest {
        val cartIds = listOf("C1", "C2")
        repository.removeCartsByIds(cartIds)
        coVerify(exactly = 1) { dataSource.removeCartsByIds(cartIds) }
    }

    @Test
    fun `removeCartByRestaurantId - when called - should call dataSource removeCartItemByRestaurantId`() = runTest {
        val resId = "RES-001"
        repository.removeCartByRestaurantId(resId)
        coVerify(exactly = 1) { dataSource.removeCartItemByRestaurantId(resId) }
    }

    @Test
    fun `updateCartQuantity - when incrementing - should call dataSource with isIncrement true`() = runTest {
        val cartId = "C1"
        repository.updateCartQuantity(cartId, isIncrement = true)
        coVerify(exactly = 1) { dataSource.updateCartQuantity(cartId, true) }
    }

    @Test
    fun `updateCartIsHidden - when called - should call dataSource updateIsHidden`() = runTest {
        val ids = listOf("C1")
        repository.updateCartIsHidden(ids, true)
        coVerify(exactly = 1) { dataSource.updateIsHidden(ids, true) }
    }

    @Test
    fun `updateCartNotes - when called - should call dataSource updateNotes`() = runTest {
        val cartId = "C1"
        val newNotes = "Extra Spicy please"
        repository.updateCartNotes(cartId, newNotes)
        coVerify(exactly = 1) { dataSource.updateNotes(cartId, newNotes) }
    }

    @Test
    fun `removeHiddenCart - when executed - should call dataSource removeHiddenCart once`() = runTest {
        repository.removeHiddenCart()
        coVerify(exactly = 1) { dataSource.removeHiddenCart() }
    }

    @Test
    fun `observeCartByMenuId - when cart item not found - should emit null`() = runTest {
        val menuId = "M1"
        every { dataSource.observeCartByMenuId(menuId) } returns flowOf(null)
        repository.observeCartByMenuId(menuId).test {
            val result = awaitItem()
            assertEquals(null, result)
            awaitComplete()
        }
    }

    @Test
    fun `observeCartByMenuId - when menu exists - should emit mapped domain model`() = runTest {
        val menuId = "M1"
        every { dataSource.observeCartByMenuId(menuId) } returns flowOf(mockEntity)
        repository.observeCartByMenuId(menuId).test {
            val result = awaitItem()
            assertEquals(menuId, result?.menuId)
            awaitComplete()
        }
    }

    @Test
    fun `getAllCartWithDetails - when cart item empty - should emit empty list`() = runTest {
        every { dataSource.getAllCartWithDetails() } returns flowOf(emptyList())

        repository.getAllCartWithDetails().test {
            val result = awaitItem()
            assertEquals(0, result.menus.size)
            awaitComplete()
        }
    }

    @Test
    fun `getAllCartWithDetails - when cart item is exist - should emit mapped domain model`() = runTest {
        every { dataSource.getAllCartWithDetails() } returns flowOf(listOf(mockCartMenuEntity))

        repository.getAllCartWithDetails().test {
            val result = awaitItem()
            assertEquals(1, result.menus.size)
            assertEquals("RES-001", result.restaurant.id)
            awaitComplete()
        }
    }

    @Test
    fun `getCartsByRestaurantId - when carts exist for restaurant - should emit mapped domain model`() = runTest {
        val resId = "RES-001"
        every { dataSource.getCartByRestaurantId(resId) } returns flowOf(listOf(mockCartMenuEntity))

        repository.getCartsByRestaurantId(resId).test {
            val result = awaitItem()
            assertEquals(1, result.menus.size)
            assertEquals(resId, result.restaurant.id)
            awaitComplete()
        }
    }
}