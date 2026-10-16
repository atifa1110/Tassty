package com.example.core.data.source.remote.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.example.core.data.model.MenuDto
import com.example.core.data.source.remote.datasource.MenuNetworkDataSource
import com.example.core.data.source.remote.network.TasstyResponse

class RecommendedMenuPagingSource(
    private val remoteDataSource: MenuNetworkDataSource
) : PagingSource<Int, MenuDto>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, MenuDto> {
        return try {
            val position = params.key ?: 1
            val limit = params.loadSize

            if (position > 1) {
                kotlinx.coroutines.delay(1000)
            }

            val response = remoteDataSource.getRecommendedMenus(page = position, limit = limit)

            when (response) {
                is TasstyResponse.Success -> {
                    val data = response.data ?: emptyList()
                    LoadResult.Page(
                        data = data,
                        prevKey = if (position == 1) null else position - 1,
                        nextKey = if (data.isEmpty()) null else position + 1
                    )
                }
                is TasstyResponse.Error -> {
                    LoadResult.Error(Exception(response.meta.message))
                }
                else -> {
                    LoadResult.Error(Exception("Unknown error"))
                }
            }
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

    override fun getRefreshKey(state: PagingState<Int, MenuDto>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(1)
        }
    }
}