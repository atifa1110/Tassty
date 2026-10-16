package com.example.tassty.screen.recommended_menu

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.example.core.ui.model.MenuUiModel
import com.example.tassty.component.CollectionAddContent
import com.example.tassty.component.CollectionContent
import com.example.tassty.component.CustomBottomSheet
import com.example.tassty.component.EmptyFavoriteContent
import com.example.tassty.component.ErrorScreen
import com.example.tassty.component.FoodWideListCard
import com.example.tassty.component.LoadingRowState
import com.example.tassty.component.MenuDetailTopAppBar
import com.example.tassty.component.ShimmerFoodWideListCard
import com.example.tassty.component.shimmerLoadingAnimation
import com.example.tassty.screen.bestseller.HeaderContent
import com.example.tassty.screen.bestseller.loadingSection
import com.example.tassty.screen.detailmenu.loadingMenuSection
import com.example.tassty.screen.detailrestaurant.ShoppingCartBottomBar
import com.example.tassty.ui.theme.LocalCustomColors

@Composable
fun RecommendedMenuScreen(
    onNavigateBack:() -> Unit,
    onNavigateToDetailMenu:(String) -> Unit,
    viewModel: RecommendedMenuViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val lazyPagingItems = viewModel.pagedMenusFlow.collectAsLazyPagingItems()

    RecommendedMenuContent(
        uiState = uiState,
        lazyPagingItems = lazyPagingItems,
        onFavoriteClick = viewModel::onMenuFavorite,
        onNavigateBack = onNavigateBack,
        onNavigateToDetailMenu = onNavigateToDetailMenu,
        onQueryChanged = viewModel::onQueryChanged
    )

    CustomBottomSheet(
        visible = uiState.isCollectionSheetVisible,
        onDismiss = { viewModel.onShowCollectionSheet() }
    ) {
        CollectionContent(
            items = uiState.collections,
            onCollectionSelected = {id, check -> viewModel.onCollectionCheckChange(id)},
            onSaveCollectionClick = {viewModel.onSaveToCollection()},
            onAddCollectionClick = { viewModel.onShowAddCollectionSheet() }
        )
    }

    CustomBottomSheet(
        visible = uiState.isAddCollectionSheet,
        dismissOnClickOutside = false,
        onDismiss = {}
    ) {
        CollectionAddContent (
            collectionName = uiState.newCollectionName,
            onValueName = viewModel::onNewCollectionNameChanged,
            onDismissClick = viewModel::onDismissAddCollectionSheet,
            onAddCollection = viewModel::onCreateNewCollection
        )
    }

}

@Composable
fun RecommendedMenuContent(
    uiState: RecommendedMenuUiState,
    lazyPagingItems: LazyPagingItems<MenuUiModel>,
    onFavoriteClick: (MenuUiModel) -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToDetailMenu: (String) -> Unit,
    onQueryChanged: (String) -> Unit
) {
    val scrollState = rememberLazyListState()

    val isScrolled by remember {
        derivedStateOf {
            scrollState.firstVisibleItemIndex > 0 ||
                    scrollState.firstVisibleItemScrollOffset > 100
        }
    }

    val iconBgColor by animateColorAsState(
        targetValue = if (isScrolled) {
            LocalCustomColors.current.cardBackground
        } else {
            LocalCustomColors.current.topBarBackgroundColor
        },
        animationSpec = tween(300),
        label = "iconBackground"
    )

    val appBarAlpha by animateFloatAsState(
        targetValue = if (isScrolled) 1f else 0f,
        animationSpec = tween(300),
        label = "alpha"
    )

    val isInitialLoading =
        lazyPagingItems.loadState.refresh is LoadState.Loading

    val isInitialError =
        lazyPagingItems.loadState.refresh is LoadState.Error

    Scaffold(
        containerColor = LocalCustomColors.current.background,
        bottomBar = {
            if (uiState.totalItems > 0) {
                ShoppingCartBottomBar(
                    itemCount = uiState.totalItems,
                    totalPrice = uiState.totalPrice,
                    onCartClick = {}
                )
            }
        }
    ) { padding ->
        BoxWithConstraints(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .background(Color.Transparent)
        ) {
            LazyColumn(
                state = scrollState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                item(key = "header_content") {
                    HeaderContent(
                        title = "Recommended for you!",
                        highlightText = "Handpicked favorites just for you today!",
                        fixedHeight = maxHeight,
                        imageUrl = uiState.imageUrl,
                        query = uiState.query,
                        onQueryChanged = onQueryChanged
                    )
                }

                when {
                    isInitialLoading -> {
                        loadingRecommendedSection()
                    }

                    isInitialError -> {
                        item(key = "error_content") {
                            ErrorScreen()
                        }
                    }

                    lazyPagingItems.itemCount == 0 -> {
                        item(key = "empty_content") {
                            Spacer(Modifier.height(24.dp))

                            EmptyFavoriteContent(
                                onClick = {}
                            )
                        }
                    }

                    else -> {
                        item(key = "spacer") {
                            Spacer(Modifier.height(24.dp))
                        }

                        items(
                            count = lazyPagingItems.itemCount,
                            key = { index ->
                                val item = lazyPagingItems.peek(index)
                                if (item != null) {
                                    "${item.id}_$index"
                                } else {
                                    "menu_$index"
                                }
                            }
                        ) { index ->
                            val item = lazyPagingItems[index]

                            if (item != null) {
                                Column(
                                    modifier = Modifier.padding(
                                        horizontal = 24.dp
                                    )
                                ) {
                                    FoodWideListCard(
                                        menu = item,
                                        onFavoriteClick = {
                                            onFavoriteClick(item)
                                        },
                                        onAddToCart = {
                                            onNavigateToDetailMenu(item.id)
                                        }
                                    )

                                    Spacer(Modifier.height(12.dp))
                                }
                            }
                        }

                        // Append loading footer
                        item(key = "loading_more") {
                            when (lazyPagingItems.loadState.append) {
                                is LoadState.Loading -> {
                                    LoadingRowState()
                                }

                                is LoadState.Error -> {
                                    androidx.compose.material3.TextButton(
                                        onClick = {
                                            lazyPagingItems.retry()
                                        },
                                        modifier = Modifier.padding(
                                            horizontal = 24.dp
                                        )
                                    ) {
                                        Text(
                                            text = "Retry loading menus"
                                        )
                                    }
                                }

                                is LoadState.NotLoading -> Unit
                            }
                        }
                    }
                }
            }

            MenuDetailTopAppBar(
                iconBackground = iconBgColor,
                onBackClick = onNavigateBack,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .background(
                        LocalCustomColors.current.background.copy(
                            alpha = appBarAlpha
                        )
                    )
            )
        }
    }
}

fun LazyListScope.loadingRecommendedSection(){
    item {
        Spacer(Modifier.height(32.dp))
    }

    items(count = 4) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 24.dp)) {
            ShimmerFoodWideListCard()
            Spacer(Modifier.height(12.dp))
        }
    }
}
