package com.example.tassty.screen.search

import android.content.Context
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.data.source.remote.network.Resource
import com.example.core.ui.model.CategoryUiModel
import com.example.core.ui.model.MenuUiModel
import com.example.core.ui.model.RestaurantUiModel
import com.example.core.ui.model.SearchItemUiModel
import com.example.tassty.R
import com.example.tassty.component.CategoryList
import com.example.tassty.component.CustomBottomSheet
import com.example.tassty.component.Divider32
import com.example.tassty.component.ErrorListState
import com.example.tassty.component.FilterContent
import com.example.tassty.component.FilterSection
import com.example.tassty.component.FoodNameGridCard
import com.example.tassty.component.HorizontalTitleSection
import com.example.tassty.component.RestaurantTinyGridCard
import com.example.tassty.component.SearchBar
import com.example.tassty.component.SearchKeywordSection
import com.example.tassty.component.ShimmerCategoryStaggeredList
import com.example.tassty.component.ShimmerHorizontalTitleButtonSection
import com.example.tassty.component.ShimmerListSearchChip
import com.example.tassty.component.ShimmerRestaurantTinyGridCard
import com.example.tassty.component.SortContent
import com.example.tassty.component.TopBarButton
import com.example.tassty.component.filterListSection
import com.example.tassty.ui.theme.LocalCustomColors
import com.example.tassty.ui.theme.LocalCustomTypography
import com.example.tassty.ui.theme.Neutral10
import com.example.tassty.ui.theme.Orange500
import com.example.tassty.ui.theme.TasstyTheme
import com.example.tassty.util.MenuPreviewData
import com.example.tassty.util.RestaurantPreviewData
import com.example.tassty.util.UserData
import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.toImmutableList

@Composable
fun SearchScreen(
    onNavigateBack:() -> Unit,
    onNavigateToDetail:(String) -> Unit,
    viewModel: SearchViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isPopularExpanded by viewModel.isPopularExpanded.collectAsState()

    SearchRoute(
        context = context,
        isPopularExpanded = isPopularExpanded,
        uiState = uiState,
        onExpandClick = {viewModel.onEvent(SearchEvent.ExpandPopular)},
        onQueryChange = {viewModel.onEvent(SearchEvent.ChangeQuery(it))},
        onFilterClick = {viewModel.onEvent(SearchEvent.ShowFilterSheet)},
        onSortClick = {viewModel.onEvent(SearchEvent.ShowSortSheet)},
        onNavigateToDetail = onNavigateToDetail,
        onNavigateBack = onNavigateBack,
        onCategoryClick = {viewModel.onEvent(SearchEvent.SelectCategory(it))}
    )

    CustomBottomSheet(
        visible = uiState.isFilterSheetVisible,
        dismissOnClickOutside = false,
        onDismiss = {viewModel.onEvent(SearchEvent.ResetFilter)}
    ) {
        FilterContent(
            rupiahPriceRanges = uiState.priceRanges,
            restoRatingsOptions = uiState.ratingsOptions,
            modesOptions = uiState.modesOptions,
            cuisineOption = uiState.cuisineOptions,
            onUpdateDraftFilter = {category,key -> viewModel.onEvent(SearchEvent.UpdateDraftFilter(category,key))},
            onApplyFilter = {viewModel.onEvent(SearchEvent.ApplyFilters)},
            onResetFilter = {viewModel.onEvent(SearchEvent.ResetFilter)}
        )
    }

    CustomBottomSheet(
        visible = uiState.isSortSheetVisible,
        dismissOnClickOutside = false,
        onDismiss = {}
    ) {
        SortContent(
            sortList = uiState.sortList,
            onUpdateDraftFilter = {category , key-> viewModel.onEvent(SearchEvent.UpdateDraftFilter(category,key))},
            onApplySort = {viewModel.onEvent(SearchEvent.ApplySort)},
            onResetSort = {viewModel.onEvent(SearchEvent.ResetSort)}
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchRoute(
    context: Context,
    isPopularExpanded : Boolean,
    uiState: SearchUiState,
    onQueryChange: (String) -> Unit,
    onFilterClick: () -> Unit,
    onSortClick: () -> Unit,
    onExpandClick :() -> Unit,
    onNavigateToDetail:(String) -> Unit,
    onNavigateBack:() -> Unit,
    onCategoryClick:(String) -> Unit
) {
    Scaffold(
        containerColor = LocalCustomColors.current.background,
        topBar = {
            Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)) {
                CenterAlignedTopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = LocalCustomColors.current.background
                    ),
                    title = {
                        Text(
                            text = stringResource(R.string.search),
                            style = LocalCustomTypography.current.h5Bold,
                            color = LocalCustomColors.current.headerText
                        )
                    },
                    navigationIcon = {
                        TopBarButton(
                            icon = R.drawable.arrow_left,
                            boxColor = LocalCustomColors.current.topBarBackgroundColor,
                            iconColor = LocalCustomColors.current.iconFocused,
                            onClick = onNavigateBack
                        )
                    },
                    actions = {
                        if (uiState.isSearching) {
                            TopBarButton(
                                icon = R.drawable.filter,
                                boxColor = Orange500,
                                iconColor = Neutral10,
                                onClick = onFilterClick
                            )
                        }
                    }
                )
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = PaddingValues(top = 12.dp,bottom = 24.dp),
        ) {
            item(key = "search_bar") {
                Column(Modifier.padding(horizontal = 24.dp)) {
                    SearchBar(
                        value = uiState.query,
                        onValueChange = { onQueryChange(it) },
                        isTransparentMode = false
                    )
                }
            }

            item (key = "search_content"){
                AnimatedContent(targetState = uiState.isSearching) { isSearching ->
                    Column {
                        if (isSearching) {
                            Spacer(Modifier.height(12.dp))
                            FilterSection (
                                option = uiState.activeFilters,
                                onSortClick = onSortClick
                            )
                            Divider32()
                        }
                    }
                }
            }

            if (uiState.isSearching) {
                filterListSection(
                    context = context,
                    resource = uiState.queryResult,
                    onNavigateToDetail = onNavigateToDetail
                )
            } else {
                item(key = "search_history") {
                    Spacer(Modifier.height(16.dp))
                    SearchHistorySection(
                        historyItems = uiState.history,
                        onItemClick = onQueryChange
                    )
                }
                item(key = "search_popular") {
                    SearchPopularSection(
                        resource = uiState.popular,
                        isPopularExpanded = isPopularExpanded,
                        onExpandClick = onExpandClick,
                        onItemClick = onQueryChange
                    )
                    Divider32()
                }
                item(key = "category") {
                    CategoryListSection(
                        resource = uiState.categories,
                        onRetry = {},
                        onCategoryClick = onCategoryClick
                    )
                    Divider32()
                }
                item(key = "restaurant_section") {
                    RestaurantSection(
                        resource = uiState.restaurants,
                        onRetry = {}
                    )
                    Divider32()
                }
                item(key = "menu_section") {
                    MenuSection(
                        resource = uiState.menus,
                        onRetry = {}
                    )
                }
            }
        }
    }
}

@Composable
fun SearchHistorySection(
    historyItems: List<SearchItemUiModel>,
    onItemClick: (String) -> Unit
){
    if(historyItems.isNotEmpty()) {
        SearchKeywordSection(
            title = stringResource(R.string.your_search_history),
            items = historyItems,
            onItemClick = onItemClick,
            maxVisibleItems = 5
        )
        Divider32()
    }
}

@Composable
fun SearchPopularSection(
    resource: Resource<ImmutableList<SearchItemUiModel>>,
    isPopularExpanded: Boolean,
    onExpandClick :() -> Unit,
    onItemClick:(String) -> Unit
){
    val items = resource.data.orEmpty()
    when{
        resource.isLoading || resource.data == null -> {
            ShimmerListSearchChip()
        }

        resource.errorMessage!=null || items.isEmpty() -> {
            ErrorListState(stringResource(R.string.popular_searches)) { }
        }

        else ->{
            SearchKeywordSection(
                title = stringResource(R.string.popular_searches),
                items = resource.data?:emptyList(),
                onItemClick = onItemClick,
                onExpandClick = onExpandClick,
                maxVisibleItems = if(isPopularExpanded) Int.MAX_VALUE else 5
            )
        }
    }
}

@Composable
fun CategoryListSection(
    resource: Resource<ImmutableList<CategoryUiModel>>,
    onCategoryClick:(String) -> Unit,
    onRetry: () -> Unit
){
    val items = resource.data.orEmpty()
    when{
        resource.isLoading || resource.data == null ->{
            ShimmerCategoryStaggeredList()
        }

        resource.errorMessage!=null || items.isEmpty() ->{
            ErrorListState(
                title = stringResource(R.string.explore_by_cuisine),
                onRetry = onRetry
            )
        }

        else -> {
            CategoryList(categories = items, onCategoryClick = onCategoryClick)
        }
    }
}

@Composable
fun RestaurantSection(
    resource: Resource<ImmutableList<RestaurantUiModel>>,
    onRetry: () -> Unit,
) {
    val items = resource.data.orEmpty()
    when{
        resource.isLoading || resource.data == null ->{
            ShimmerHorizontalTitleButtonSection {
                items(4){
                    ShimmerRestaurantTinyGridCard()
                }
            }
        }
        resource.errorMessage!=null || items.isEmpty()-> {
            ErrorListState(
                title = stringResource(R.string.restos_you_ve_searched),
                onRetry = onRetry
            )
        }
        else ->{
            HorizontalTitleSection(
                title = stringResource(R.string.restos_you_ve_searched)
            ) {
                items(
                    items = items,
                    key = { it.id }
                ) { restaurant ->
                    RestaurantTinyGridCard(
                        restaurant = restaurant
                    )
                }
            }
        }
    }
}

@Composable
fun MenuSection(
    resource: Resource<ImmutableList<MenuUiModel>>,
    onRetry: () -> Unit,
) {
    val items = resource.data.orEmpty()
    when {
        resource.isLoading || resource.data == null -> {
            ShimmerHorizontalTitleButtonSection {
                items(4) {
                    ShimmerRestaurantTinyGridCard()
                }
            }
        }

        resource.errorMessage != null || items.isEmpty() -> {
            ErrorListState(
                title = stringResource(R.string.menus_you_ve_searched),
                onRetry = onRetry
            )
        }

        else -> {
            HorizontalTitleSection(
                title = stringResource(R.string.menus_you_ve_searched)
            ) {
                items(
                    items = items,
                    key = { it.id }
                ) { menu ->
                    FoodNameGridCard(
                        menu = menu
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, name = "Light Mode")
@Composable
fun SearchLightPreview() {
    TasstyTheme {
        SearchRoute(
            context = LocalContext.current,
            isPopularExpanded = true,
            uiState = SearchUiState(
                history = listOf(
                    SearchItemUiModel(
                        id = "",
                        "KFC",
                        false
                    ),
                    SearchItemUiModel(
                        id = "",
                        "Kopi",
                        false
                    ),
                    SearchItemUiModel(
                        id = "",
                        "Janji Jiwa",
                        false
                    )
                ),
                popular = Resource(isLoading = true, data = listOf(
                    SearchItemUiModel(
                        id = "",
                        "KFC",
                        true
                    ),
                    SearchItemUiModel(
                        id = "",
                        "Kopi",
                        true
                    ),
                    SearchItemUiModel(
                        id = "",
                        "Janji Jiwa",
                        true
                    )
                ).toImmutableList()),
                categories = Resource(isLoading = true, data = RestaurantPreviewData.categoriesUiModel),
                restaurants = Resource(data =  RestaurantPreviewData.restaurantUiList),
                menus = Resource(data = MenuPreviewData.menuUiList),
                activeFilters = UserData.defaultFilter,
                isSearching = false,
                query = "cafe",
                queryResult = Resource(emptyList())
            ),
            onQueryChange = {},
            onFilterClick = {},
            onSortClick = {},
            onNavigateToDetail = {},
            onNavigateBack = {},
            onExpandClick = {},
            onCategoryClick = {}
        )
    }
}
