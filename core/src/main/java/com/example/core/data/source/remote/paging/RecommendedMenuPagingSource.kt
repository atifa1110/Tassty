package com.example.core.data.source.remote.paging

import androidx.paging.PagingSource
import androidx.paging.PagingState
import androidx.room.util.query
import com.example.core.data.model.MenuDto
import com.example.core.data.source.remote.datasource.MenuNetworkDataSource
import com.example.core.data.source.remote.network.TasstyResponse

class RecommendedMenuPagingSource(
    private val remoteDataSource: MenuNetworkDataSource,
    private val query: String,
) : PagingSource<Int, MenuDto>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, MenuDto> {
        return try {
            val page = params.key ?: 1
            val limit = params.loadSize

            if (page > 1) {
                kotlinx.coroutines.delay(1000)
            }

            val response = remoteDataSource.getRecommendedMenus(query= query ,page = page, limit = limit)

            when (response) {
                is TasstyResponse.Success -> {
                    val data = response.data ?: emptyList()
                    LoadResult.Page(
                        data = data,
                        prevKey = if (page == 1) null else page - 1,
                        nextKey = if (data.isEmpty()) null else page + 1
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