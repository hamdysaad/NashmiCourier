package com.mnasat.nashmi.courier.domain

import androidx.paging.PagingSource
import androidx.paging.PagingState


abstract class AbstractPagingSource<U : Any> {
    open val startPageIndex = 1
    open var nextPage: Boolean = true

    fun getPagingSource(): PagingSource<Int, U> {
        return object : PagingSource<Int, U>() {
            override suspend fun load(params: LoadParams<Int>): LoadResult<Int, U> {
                val position = params.key ?: startPageIndex
                return try {
                    val response = fetchData(position, params.loadSize)

                    LoadResult.Page(
                        data = response,
                        prevKey = if (position == startPageIndex) null else position - 1,
                        nextKey = if (!hasNextPages()) null else position + 1
                    )

                } catch (exception: Throwable) {
                    LoadResult.Error<Int, U>(exception)
                }
            }

            override fun getRefreshKey(state: PagingState<Int, U>): Int? {
                return state.anchorPosition?.let { anchorPosition ->
                    val anchorPage = state.closestPageToPosition(anchorPosition)
                    anchorPage?.prevKey?.plus(1) ?: anchorPage?.nextKey?.minus(1)
                }
            }

        }
    }

    abstract suspend fun fetchData(PageIndex: Int, PageSize: Int): List<U>
    abstract fun hasNextPages(): Boolean

}
