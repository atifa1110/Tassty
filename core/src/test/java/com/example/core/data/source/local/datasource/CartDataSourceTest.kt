package com.example.core.data.source.local.datasource

import app.cash.turbine.test
import com.example.core.data.model.AuthStatus
import com.example.core.data.source.local.database.dao.CartDao
import com.example.core.data.source.local.database.dao.MenuDao
import com.example.core.data.source.local.database.dao.RestaurantDao
import com.example.core.data.source.local.database.entity.CartEntity
import com.example.core.data.source.local.database.entity.MenuEntity
import com.example.core.data.source.local.database.entity.RestaurantEntity
import com.example.core.data.source.local.database.model.CartWithMenuAndRestaurant
import com.example.core.data.source.local.datastore.AuthDataStore
import io.mockk.Runs
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test


class CartDataSourceTest {

    private val cartDao : CartDao = mockk()
    private val restaurantDao: RestaurantDao = mockk()
    private val menuDao : MenuDao = mockk()

    private lateinit var dataSource: CartDataSource

    @Before
    fun setup() {
        dataSource = CartDataSource(cartDao,restaurantDao, menuDao)
    }

    @Test
    fun `addToCart - when cart is completely empty - should insert new item without clearing cart`() = runTest {
        // Arrange
        val mockMenu = MenuEntity(id = "MEN-001", restaurantId = "REST-001", name = "Nasi Goreng", imageUrl = "",
            description = "", price = 10000, customizable = false
        )
        val mockRestaurant = RestaurantEntity(
            id = "REST-001", name = "Resto A", rating = 4.0, city = "", deliveryCost = 10000
        )

        coEvery { cartDao.getAnyCartItem() } returns null
        coEvery { cartDao.getCartItemByMenuIdSingle("MEN-001") } returns null

        coEvery { cartDao.clearCart() } just Runs
        coEvery { restaurantDao.upsert(any()) } just Runs
        coEvery { menuDao.upsert(any()) } just Runs
        coEvery { cartDao.insert(any()) } just Runs

        // Act
        dataSource.addToCart(
            menu = mockMenu,
            restaurant = mockRestaurant,
            quantity = 2,
            price = 20000,
            options = "original",
            optionIds = emptyList(),
            notes = ""
        )

        // Assert & Verify
        coVerify(exactly = 0) { cartDao.clearCart() }
        coVerify(exactly = 1) { restaurantDao.upsert(mockRestaurant) }
        coVerify(exactly = 1) { menuDao.upsert(mockMenu) }
        coVerify(exactly = 0) { cartDao.updateCart(any()) }

        coVerify(exactly = 1) {
            cartDao.insert(match { cartEntity ->
                cartEntity.menuId == "MEN-001" && cartEntity.restaurantId == "REST-001" &&
                        cartEntity.quantity == 2 && cartEntity.price == 20000
            })
        }
    }

    @Test
    fun `addToCart - different restaurant - should clear cart then insert new items`() = runTest {
        // Arrange
        val mockMenu = MenuEntity(id = "MEN-001", restaurantId = "REST-002", name = "Nasi Goreng", imageUrl = "",
            description = "", price = 10000, customizable = false)
        val newRestaurant = RestaurantEntity(id = "REST-002", name = "Resto B", rating = 4.0, city = "", deliveryCost = 10000)

        val existingCartItem = CartEntity(
            menuId = "MEN-001", restaurantId = "REST-001", quantity = 1, price = 20000,
            optionIds = emptyList(), options = "pedas", notes = "", isHidden = false
        )

        coEvery { cartDao.getAnyCartItem() } returns existingCartItem
        coEvery { cartDao.clearCart() } just Runs
        coEvery { restaurantDao.upsert(any()) } just Runs
        coEvery { menuDao.upsert(any()) } just Runs
        coEvery { cartDao.getCartItemByMenuIdSingle(any()) } returns null
        coEvery { cartDao.insert(any()) } just Runs

        // Act
        dataSource.addToCart(
            menu = mockMenu,
            restaurant = newRestaurant,
            quantity = 2,
            price = 20000,
            options = "pedas",
            optionIds = emptyList(),
            notes = ""
        )

        // Assert & Verify
        coVerify(exactly = 1) { cartDao.clearCart() }
        coVerify(exactly = 1) { restaurantDao.upsert(newRestaurant) }
        coVerify(exactly = 1) { menuDao.upsert(mockMenu) }
        coVerify(exactly = 1) { cartDao.insert(any()) }
    }

    @Test
    fun `addToCart - same restaurant and menu exists - should update existing cart item`() = runTest {
        // Arrange
        val mockMenu = MenuEntity(id = "MEN-001", restaurantId = "REST-001", name = "Nasi Goreng", imageUrl = "",
            description = "", price = 10000, customizable = false)
        val mockRestaurant = RestaurantEntity(id = "REST-001", name = "Resto B", rating = 4.0, city = "",
            deliveryCost = 10000)

        val currentCart = CartEntity(
            cartId = "CART-001",
            menuId = "MEN-001", restaurantId = "REST-001", quantity = 1, price = 20000,
            optionIds = emptyList(), options = "pedas", notes = "", isHidden = false
        )

        coEvery { cartDao.getAnyCartItem() } returns currentCart
        coEvery { restaurantDao.upsert(any()) } just Runs
        coEvery { menuDao.upsert(any()) } just Runs
        coEvery { cartDao.getCartItemByMenuIdSingle("MEN-001") } returns currentCart
        coEvery { cartDao.updateCart(any()) } just Runs

        // Act
        dataSource.addToCart(
            mockMenu,
            mockRestaurant,
            quantity = 2,
            price = 30000,
            "Sedang",
            emptyList(),
            "")

        // Assert & Verify
        coVerify(exactly = 0) { cartDao.clearCart() }
        coVerify(exactly = 1) { cartDao.updateCart(match { it.cartId == "CART-001" && it.quantity == 2 }) }
        coVerify(exactly = 0) { cartDao.insert(any()) }
    }

    @Test
    fun `removeCartItem - should call cartDao deleteById`() = runTest {
        // Arrange
        val cartId = "CART-123"
        coEvery { cartDao.deleteById(cartId) } just Runs

        // Act
        dataSource.removeCartItem(cartId)

        // Assert & Verify
        coVerify(exactly = 1) { cartDao.deleteById(cartId) }
    }

    @Test
    fun `removeCartsByIds - should call cartDao deleteMultipleCarts`() = runTest {
        // Arrange
        val cartIds = listOf("CART-1", "CART-2", "CART-3")
        coEvery { cartDao.deleteMultipleCarts(cartIds) } just Runs

        // Act
        dataSource.removeCartsByIds(cartIds)

        // Assert & Verify
        coVerify(exactly = 1) { cartDao.deleteMultipleCarts(cartIds) }
    }

    @Test
    fun `removeCartItemByRestaurantId - should call cartDao deleteByRestaurantId`() = runTest {
        // Arrange
        val restaurantId = "REST-001"
        coEvery { cartDao.deleteByRestaurantId(restaurantId) } just Runs

        // Act
        dataSource.removeCartItemByRestaurantId(restaurantId)

        // Assert & Verify
        coVerify(exactly = 1) { cartDao.deleteByRestaurantId(restaurantId) }
    }

    @Test
    fun `removeHiddenCart - should call cartDao clearHiddenCart`() = runTest {
        // Arrange
        coEvery { cartDao.clearHiddenCart() } just Runs

        // Act
        dataSource.removeHiddenCart()

        // Assert & Verify
        coVerify(exactly = 1) { cartDao.clearHiddenCart() }
    }

    @Test
    fun `updateCartQuantity - when isIncrement true - should call incrementQuantity`() = runTest {
        coEvery { cartDao.incrementQuantity("CART-001") } just Runs

        dataSource.updateCartQuantity("CART-001", isIncrement = true)

        coVerify(exactly = 1) { cartDao.incrementQuantity("CART-001") }
        coVerify(exactly = 0) { cartDao.decrementQuantity(any()) }
    }

    @Test
    fun `updateCartQuantity - when isIncrement false - should call decrementQuantity`() = runTest {
        coEvery { cartDao.decrementQuantity("CART-001") } just Runs

        dataSource.updateCartQuantity("CART-001", isIncrement = false)

        coVerify(exactly = 1) { cartDao.decrementQuantity("CART-001") }
        coVerify(exactly = 0) { cartDao.incrementQuantity(any()) }
    }

    @Test
    fun `updateIsHidden - should call cartDao updateIsHiddenMultiple`() = runTest {
        // Arrange
        val cartIds = listOf("CART-1", "CART-2")
        val isHidden = true
        coEvery { cartDao.updateIsHiddenMultiple(cartIds, isHidden) } just Runs

        // Act
        dataSource.updateIsHidden(cartIds, isHidden)

        // Assert & Verify
        coVerify(exactly = 1) { cartDao.updateIsHiddenMultiple(cartIds, isHidden) }
    }

    @Test
    fun `updateNotes - should call cartDao updateNotes`() = runTest {
        // Arrange
        val cartId = "CART-123"
        val notes = "Minta sendok garpu ya"
        coEvery { cartDao.updateNotes(cartId, notes) } just Runs

        // Act
        dataSource.updateNotes(cartId, notes)

        // Assert & Verify
        coVerify(exactly = 1) { cartDao.updateNotes(cartId, notes) }
    }

    @Test
    fun `observeCartByMenuId - should emit CartEntity from cartDao`() = runTest {
        // Arrange
        val menuId = "MEN-001"
        val expectedCartItem = CartEntity(
            cartId = "CART-001",
            menuId = menuId,
            restaurantId = "REST-001",
            quantity = 1,
            price = 15000,
            optionIds = emptyList(),
            options = "",
            notes = "",
            isHidden = false
        )

        every { cartDao.observeCartItemByMenuId(menuId) } returns flowOf(expectedCartItem)
        dataSource.observeCartByMenuId(menuId).test {
            val actualItem = awaitItem()

            assertNotNull(actualItem)
            assertEquals("CART-001", actualItem?.cartId)
            assertEquals(menuId, actualItem?.menuId)

            awaitComplete()
        }
    }

    @Test
    fun `getAllCartWithDetails - should emit list of cart details from cartDao`() = runTest {
        // Arrange
        val mockCartDetail = mockk<CartWithMenuAndRestaurant>()
        val expectedList = listOf(mockCartDetail)

        every { cartDao.getCartWithDetails() } returns flowOf(expectedList)

        dataSource.getAllCartWithDetails().test {
            val actualList = awaitItem()

            assertEquals(1, actualList.size)
            assertEquals(expectedList, actualList)

            awaitComplete()
        }
    }

    @Test
    fun `getCartByRestaurantId - should correctly filter cart items by restaurant id`() = runTest {
        // Arrange
        val targetResId = "REST-001"

        val itemFromRestoA = mockk<CartWithMenuAndRestaurant> {
            every { cart } returns mockk { every { restaurantId } returns targetResId }
        }
        val itemFromRestoB = mockk<CartWithMenuAndRestaurant> {
            every { cart } returns mockk { every { restaurantId } returns "REST-002" }
        }

        val mixedList = listOf(itemFromRestoA, itemFromRestoB)
        every { cartDao.getCartWithDetails() } returns flowOf(mixedList)

        // Act & Assert
        dataSource.getCartByRestaurantId(targetResId).test {
            val filteredList = awaitItem()
            assertEquals(1, filteredList.size)
            assertEquals(targetResId, filteredList.first().cart.restaurantId)

            awaitComplete()
        }
    }
}