package com.example.tassty.utils

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.example.core.domain.model.MenuStatus
import com.example.core.ui.mapper.toUiModel
import com.example.core.ui.model.MenuUiModel
import com.example.core.ui.model.RestaurantUiModel
import com.example.tassty.util.MenuPreviewData
import com.example.tassty.util.RestaurantPreviewData
import kotlinx.coroutines.awaitCancellation

class ErrorPagingSource<T : Any> : PagingSource<Int, T>() {
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, T> {
        return LoadResult.Error(RuntimeException("Failed to load menu"))
    }

    override fun getRefreshKey(state: PagingState<Int, T>): Int? = null
}

class LoadingPagingSource<T : Any> : PagingSource<Int, T>() {
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, T> {
       awaitCancellation()
    }

    override fun getRefreshKey(state: PagingState<Int, T>): Int? = null
}

class AppendLoadingPagingSource : PagingSource<Int, MenuUiModel>() {
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, MenuUiModel> {
        val page = params.key ?: 1
        return if (page == 1) {
            LoadResult.Page(
                data = listOf(
                    MenuUiModel(
                        id = "MEN-001",
                        name = "Shabu Premium",
                        imageUrl = "...",
                        description = "Lorem ipsum dolor sit amet...",
                        price = 150000,
                        soldCount = 120,
                        rank = 1,
                        isAvailable = true,
                        customizable = false,
                        maxQuantity = 3,
                        menuStatus = MenuStatus.AVAILABLE,
                        restaurant = RestaurantPreviewData.restaurants[0].toUiModel(),
                        isWishlist = false
                    ),
                    MenuUiModel(
                        id = "MEN-002",
                        name = "Burger",
                        imageUrl = "...",
                        description = "Lorem ipsum dolor sit amet...",
                        price = 150000,
                        soldCount = 120,
                        rank = 1,
                        isAvailable = true,
                        customizable = false,
                        maxQuantity = 3,
                        menuStatus = MenuStatus.AVAILABLE,
                        restaurant = RestaurantPreviewData.restaurants[0].toUiModel(),
                        isWishlist = false
                    ),
                    MenuUiModel(
                        id = "MEN-003",
                        name = "Rice Box",
                        imageUrl = "...",
                        description = "Lorem ipsum dolor sit amet...",
                        price = 150000,
                        soldCount = 120,
                        rank = 1,
                        isAvailable = true,
                        customizable = false,
                        maxQuantity = 3,
                        menuStatus = MenuStatus.AVAILABLE,
                        restaurant = RestaurantPreviewData.restaurants[0].toUiModel(),
                        isWishlist = false
                    ),
                    MenuUiModel(
                        id = "MEN-004",
                        name = "Americano",
                        imageUrl = "...",
                        description = "Lorem ipsum dolor sit amet...",
                        price = 150000,
                        soldCount = 120,
                        rank = 1,
                        isAvailable = true,
                        customizable = false,
                        maxQuantity = 3,
                        menuStatus = MenuStatus.AVAILABLE,
                        restaurant = RestaurantPreviewData.restaurants[0].toUiModel(),
                        isWishlist = false
                    )
                ),
                prevKey = null,
                nextKey = 2
            )
        } else {
            awaitCancellation()
        }
    }

    override fun getRefreshKey(state: PagingState<Int, MenuUiModel>): Int? = null
}

class AppendErrorPagingSource : PagingSource<Int, MenuUiModel>() {
    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, MenuUiModel> {
        val page = params.key ?: 1
        return if (page == 1) {
            LoadResult.Page(
                data = listOf(
                    MenuUiModel(
                        id = "MEN-001",
                        name = "Shabu Premium",
                        imageUrl = "...",
                        description = "Lorem ipsum dolor sit amet...",
                        price = 150000,
                        soldCount = 120,
                        rank = 1,
                        isAvailable = true,
                        customizable = false,
                        maxQuantity = 3,
                        menuStatus = MenuStatus.AVAILABLE,
                        restaurant = RestaurantPreviewData.restaurants[0].toUiModel(),
                        isWishlist = false
                    ),
                    MenuUiModel(
                        id = "MEN-002",
                        name = "Burger",
                        imageUrl = "...",
                        description = "Lorem ipsum dolor sit amet...",
                        price = 150000,
                        soldCount = 120,
                        rank = 1,
                        isAvailable = true,
                        customizable = false,
                        maxQuantity = 3,
                        menuStatus = MenuStatus.AVAILABLE,
                        restaurant = RestaurantPreviewData.restaurants[0].toUiModel(),
                        isWishlist = false
                    ),
                    MenuUiModel(
                        id = "MEN-003",
                        name = "Rice Box",
                        imageUrl = "...",
                        description = "Lorem ipsum dolor sit amet...",
                        price = 150000,
                        soldCount = 120,
                        rank = 1,
                        isAvailable = true,
                        customizable = false,
                        maxQuantity = 3,
                        menuStatus = MenuStatus.AVAILABLE,
                        restaurant = RestaurantPreviewData.restaurants[0].toUiModel(),
                        isWishlist = false
                    ),
                    MenuUiModel(
                        id = "MEN-004",
                        name = "Americano",
                        imageUrl = "...",
                        description = "Lorem ipsum dolor sit amet...",
                        price = 150000,
                        soldCount = 120,
                        rank = 1,
                        isAvailable = true,
                        customizable = false,
                        maxQuantity = 3,
                        menuStatus = MenuStatus.AVAILABLE,
                        restaurant = RestaurantPreviewData.restaurants[0].toUiModel(),
                        isWishlist = false
                    )
                ),
                prevKey = null,
                nextKey = 2
            )
        } else {
            LoadResult.Error(RuntimeException("Failed to load menu"))
        }
    }

    override fun getRefreshKey(state: PagingState<Int, MenuUiModel>): Int? = null
}