package com.example.tassty.screen.recommended_menu

import com.example.core.data.source.remote.network.Resource
import com.example.core.ui.model.CollectionUiModel
import com.example.core.ui.model.MenuUiModel
import kotlinx.collections.immutable.ImmutableList

class RecommendedMenuUiState (
    val menus : Resource<ImmutableList<MenuUiModel>> = Resource(),
    val query: String = "",
    val imageUrl: String = "https://orhgedegvwjyxyzagbza.supabase.co/storage/v1/object/public/Icon/image/top-view-table-full-food.jpg",
    val totalItems: Int = 0,
    val totalPrice: Int = 0,
    val isAddCollectionSheet: Boolean = false,
    val isCollectionSheetVisible: Boolean = false,
    val collections : ImmutableList<CollectionUiModel>? = null,
    val newCollectionName: String = ""
)

data class RecommendedMenuInternalState (
    val query: String = "",
    val selectedMenu: MenuUiModel? = null,
    val selectedCollectionIds: Set<String> = emptySet(),
    val isAddCollectionSheet: Boolean = false,
    val isCollectionSheetVisible: Boolean = false,
    val newCollectionName: String = ""
)

sealed class RecommendedMenuEvent{
    data class ShowMessage(val message: String) : RecommendedMenuEvent()
}

