package com.mnasat.nashmi.courier.domain

import androidx.paging.PagingSource


abstract class AbstractPagingSource<U : Any> {
    open val startPageIndex = 1

    fun getPagingSource(): PagingSource<Int, U> {
        return object : PagingSource<Int, U>() {
            override suspend fun load(params: LoadParams<Int>): LoadResult<Int, U> {
                val position = params.key ?: startPageIndex
                return try {
                    val response = fetchData(position, params.loadSize)

                    LoadResult.Page(
                        data = response,
                        prevKey = if (position == startPageIndex) null else position - 1,
                        nextKey = if (response.isEmpty()) null else position + 1
                    )

                } catch (exception: Throwable) {
                    LoadResult.Error<Int, U>(exception)
                }
            }

        }
    }

    abstract suspend fun fetchData(PageIndex: Int, PageSize: Int): List<U>
}
