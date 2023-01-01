package base.shgardi.basestructure.paging

import androidx.paging.*
import base.shgardi.basestructure.data_layer.Resource

abstract class AbstractPagingLibrary<T : Any>(pageSize: Int = 20) {


    private var pager: Pager<Int, T>


    init {

        pager = Pager(PagingConfig(pageSize)) {

            object : PagingSource<Int, T>() {

                override suspend fun load(params: LoadParams<Int>): LoadResult<Int, T> {
                    try {
                        onParams(params)
                        if (params.key == null)
                            initialRequestStatus(Resource.loading(null))
                        val items = getItems() ?: emptyList()
                        if (params.key == null)
                            initialRequestStatus(
                                if (items.isNullOrEmpty()) Resource.empty() else Resource.success(items)
                            )
                        val currentPage = getCurrentPage(params)
                        val nextPage = currentPage + 1
                        incrementPage()

                        return LoadResult.Page(
                            data = items,
                            prevKey = if (params.key == null) null else currentPage,
                            nextKey = if (!hasNextPages(items, params)) null else nextPage
                        )

                    } catch (e: Exception) {
                        e.printStackTrace()
                        val errorMsg = getError(e)
                        if (params.key == null)
                            initialRequestStatus(Resource.error(errorMsg))
                        return LoadResult.Error(Throwable(errorMsg))
                    }
                }

                override fun getRefreshKey(state: PagingState<Int, T>): Int? {
                    return null
                }
            }
        }

    }

    abstract fun initialRequestStatus(resourceV2: Resource<List<T>>)

    abstract fun getError(e: Exception): String?

    fun asPager() = pager

    fun asFlow() = pager.flow

    abstract fun hasNextPages(items: List<T>, params: PagingSource.LoadParams<Int>): Boolean

    abstract fun onParams(params: PagingSource.LoadParams<Int>)

    abstract suspend fun getItems(): List<T>?

    abstract fun incrementPage()

    abstract fun getCurrentPage(params: PagingSource.LoadParams<Int>): Int

    fun onError(e: Exception) {
        e.printStackTrace()
    }


}