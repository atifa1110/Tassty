package com.example.core.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.example.core.data.mapper.toDomain
import com.example.core.data.source.local.cache.MenuCache
import com.example.core.data.source.local.datasource.CleanDataSource
import com.example.core.data.source.remote.datasource.MenuNetworkDataSource
import com.example.core.data.source.remote.network.Meta
import com.example.core.data.source.remote.network.TasstyResponse
import com.example.core.data.source.remote.paging.RecommendedMenuPagingSource
import com.example.core.data.source.remote.paging.SuggestedMenuPagingSource
import com.example.core.domain.model.Menu
import com.example.core.domain.repository.MenuRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

class MenuRepositoryImpl @Inject constructor(
    private val cache: MenuCache,
    private val cleanDataSource: CleanDataSource,
    private val remoteDataSource: MenuNetworkDataSource,
): MenuRepository {

    companion object {
        private const val META_KEY_MENU_RECOMMENDED = "recommended_menus"
        private const val META_KEY_MENU_SUGGESTED = "suggested_menus"
    }

    override fun getRecommendedMenusForHome(fetchFromRemote: Boolean): Flow<TasstyResponse<List<Menu>>> = flow {
        val (cachedData, cachedMeta) = cache.getWithMeta(META_KEY_MENU_RECOMMENDED)
        if (cachedData.isNotEmpty()) {
            val menus = cachedData.map { menuDto -> menuDto.toDomain() }
            emit(
                TasstyResponse.Success(
                    data = menus,
                    meta = cachedMeta ?: Meta(400, "error", "Cache Empty", null)
                )
            )
        }

        val shouldFetch = cachedData.isEmpty() || fetchFromRemote
        if (shouldFetch) {
            emit(TasstyResponse.Loading())

            when (val result =  remoteDataSource.getRecommendedMenus(page = 1, limit = 10)) {
                is TasstyResponse.Success -> {
                    cache.saveMenus(META_KEY_MENU_RECOMMENDED, result.data ?: emptyList())
                    cache.saveMeta(META_KEY_MENU_RECOMMENDED, result.meta)

                    val menus = result.data?.map { menuDto -> menuDto.toDomain() }

                    emit(TasstyResponse.Success(menus, result.meta))
                }

                is TasstyResponse.Error -> emit(result)
                else -> {}
            }
        }
    }.flowOn(Dispatchers.IO)

    override fun getRecommendedMenusPaged(): Flow<PagingData<Menu>> {
        return Pager(
            config = PagingConfig(
                pageSize = 10,
                initialLoadSize = 10,
                enablePlaceholders = false,
                prefetchDistance = 2
            ),
            pagingSourceFactory = {
                RecommendedMenuPagingSource(remoteDataSource)
            }
        ).flow.map { pagingData ->
            pagingData.map { dto -> dto.toDomain() }
        }
    }

    override fun getSuggestedMenus(fetchFromRemote: Boolean): Flow<PagingData<Menu>> {
        return Pager(
            config = PagingConfig(
                pageSize = 10,
                initialLoadSize = 10,
                enablePlaceholders = false,
                prefetchDistance = 2
            ),
            pagingSourceFactory = {
                SuggestedMenuPagingSource(
                    cache = cache,
                    remoteDataSource = remoteDataSource,
                    fetchFromRemote = fetchFromRemote
                )
            }
        ).flow.map { pagingData ->
            pagingData.map { dto -> dto.toDomain() }
        }
    }

//    override fun getSuggestedMenus(fetchFromRemote: Boolean): Flow<TasstyResponse<List<Menu>>> = flow{
//        val cacheKey = "${META_KEY_MENU_SUGGESTED}_page_$page"
//        val (cachedData, cachedMeta) = cache.getWithMeta(cacheKey)
//        if (cachedData.isNotEmpty()) {
//            val menus = cachedData.map { menuDto -> menuDto.toDomain() }
//            emit(
//                TasstyResponse.Success(
//                    data = menus,
//                    meta = cachedMeta ?: Meta(400, "error", "Cache Empty", null)
//                )
//            )
//        }
//
//        val shouldFetch = cachedData.isEmpty() || fetchFromRemote
//        if (shouldFetch) {
//            emit(TasstyResponse.Loading())
//
//            when ( val result = remoteDataSource.getSuggestedMenus(page= page, limit = 10)) {
//                is TasstyResponse.Success -> {
//                    cache.saveMenus(cacheKey, result.data ?: emptyList())
//                    cache.saveMeta(cacheKey, result.meta)
//
//                    val menus = result.data?.map { menuDto -> menuDto.toDomain() }
//                    emit(TasstyResponse.Success(menus, result.meta))
//                }
//
//                is TasstyResponse.Error -> emit(result)
//                else -> {}
//            }
//        }
//    }.flowOn(Dispatchers.IO)

    override suspend fun runDatabaseMaintenance() {
        withContext(Dispatchers.IO){
            cleanDataSource.cleanupOrphanedData()
        }
    }
}