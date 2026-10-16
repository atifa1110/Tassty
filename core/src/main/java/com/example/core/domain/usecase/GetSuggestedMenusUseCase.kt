package com.example.core.domain.usecase

import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import com.example.core.di.ApplicationScope
import com.example.core.domain.model.Menu
import com.example.core.domain.repository.CollectionRepository
import com.example.core.domain.repository.MenuRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

class GetSuggestedMenusUseCase @Inject constructor(
    private val repository: MenuRepository,
    private val collectionRepository: CollectionRepository,
    @ApplicationScope private val applicationScope: CoroutineScope
) {
    operator fun invoke(fetchFromRemote: Boolean): Flow<PagingData<Menu>> {
        val pagedMenuFlow = repository.getSuggestedMenus(fetchFromRemote)
            .cachedIn(applicationScope)

        val favoriteIdsFlow = collectionRepository.observeFavoriteMenuIds()

        return pagedMenuFlow.combine(favoriteIdsFlow) { pagingData, favoriteIds ->
            val favoriteSet = favoriteIds.toSet()

            pagingData.map { menu ->
                menu.copy(
                    isWishlist = favoriteSet.contains(menu.id)
                )
            }
        }.cachedIn(applicationScope)
    }
}