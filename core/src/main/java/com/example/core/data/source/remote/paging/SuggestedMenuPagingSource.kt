package com.example.core.data.source.remote.paging

import android.util.Log
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.example.core.data.mapper.toDomain
import com.example.core.data.model.MenuDto
import com.example.core.data.source.local.cache.MenuCache
import com.example.core.data.source.remote.datasource.MenuNetworkDataSource
import com.example.core.data.source.remote.network.TasstyResponse
import com.example.core.domain.model.Menu
import javax.inject.Inject

class SuggestedMenuPagingSource @Inject constructor(
    private val cache: MenuCache,
    private val remoteDataSource: MenuNetworkDataSource,
    private val fetchFromRemote: Boolean = false
) : PagingSource<Int, MenuDto>() {

    private val META_KEY_MENU_SUGGESTED = "suggested_menus"

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, MenuDto> {
        val page = params.key ?: 1
        val cacheKey = "${META_KEY_MENU_SUGGESTED}_page_$page"

        Log.d(
            "SuggestedPaging",
            "load() called: page=$page, loadSize=${params.loadSize}"
        )

        return try {
            val (cachedData, cachedMeta) = cache.getWithMeta(cacheKey)

            // 1. Gunakan cache jika tersedia dan tidak force refresh
            if (cachedData.isNotEmpty() && !fetchFromRemote) {

                return LoadResult.Page(
                    data = cachedData,
                    prevKey = if (page == 1) null else page - 1,
                    nextKey = if (cachedData.size < 10) null else page + 1
                )
            }

            // 2. Cache kosong atau force refresh -> request server
            when (
                val result = remoteDataSource.getSuggestedMenus(
                    page = page,
                    limit = 10
                )
            ) {
                is TasstyResponse.Success -> {
                    val menuDto = result.data.orEmpty()

                    // 3. Update cache dengan data terbaru
                    cache.saveMenus(cacheKey, menuDto)
                    cache.saveMeta(cacheKey, result.meta)

                    LoadResult.Page(
                        data = menuDto,
                        prevKey = if (page == 1) null else page - 1,
                        nextKey = if (menuDto.size < 10) null else page + 1
                    )
                }

                is TasstyResponse.Error -> {
                    LoadResult.Error(
                        Exception("Failed to load suggested menus")
                    )
                }

                is TasstyResponse.Loading -> {
                    LoadResult.Error(
                        Exception("Unexpected loading response")
                    )
                }
            }
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, MenuDto>): Int? {
        return state.anchorPosition?.let { position ->
            state.closestPageToPosition(position)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(position)?.nextKey?.minus(1)
        }
    }

}