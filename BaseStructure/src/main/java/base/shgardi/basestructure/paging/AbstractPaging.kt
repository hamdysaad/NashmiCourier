package base.shgardi.basestructure.paging

import androidx.lifecycle.MutableLiveData
import androidx.paging.*
import base.shgardi.basestructure.app_base.data.NetworkErrorHandlerImp
import base.shgardi.basestructure.data_layer.Resource
import kotlinx.coroutines.CoroutineScope
import timber.log.Timber

abstract class AbstractPaging<T : Any, RESULT_TYPE, REPONSE_TYPE>(
    val viewModelScope: CoroutineScope,
    pageSize: Int = 20
) {


    private var pager: Pager<Int, T>

    private val pagingResultliveData = MutableLiveData<PagingResultModel<RESULT_TYPE, T>>()
    private val resultTypeLD = MutableLiveData<RESULT_TYPE>()

    private val pagingResult = PagingResultModel<RESULT_TYPE, T>()


    init {

        pager = Pager(PagingConfig(pageSize)) {

            object : PagingSource<Int, T>() {

                override suspend fun load(params: LoadParams<Int>): LoadResult<Int, T> {
                    try {

                        if (params.key == null)
                            pagingResult.initialLoad.postValue(Resource.loading(null))

                        Timber.e("load paging ${params.key}")

                        val currentPage: Int = if (params.key == null) 1 else getCurrentPage()



//                        delay(3 * 1000)

                        val res = createCall(params)

                        //Todo will be remove
//                        if(getCurrentPage() ==3){
//                            return LoadResult.Error(Throwable("Custom error message"))
//                        }

                        val items = getItems(res) ?: emptyList()

                        getResult(res, pagingResult.result, params)

                        if (params.key == null && items.isNullOrEmpty()) {
                            pagingResult.initialLoad.postValue(Resource.empty())
                        } else if (params.key == null)
                            pagingResult.initialLoad.postValue(Resource.success(items))

                        incrementPage()


                        return LoadResult.Page(
                            data = items,
                            prevKey = if (currentPage == 1) null else currentPage,
                            nextKey = getNextPage(res , items , currentPage)
                        )

                    } catch (e: Exception) {
                        e.printStackTrace()

                        val errorMsg = NetworkErrorHandlerImp().getHttpExceptionError(e)

                        if (params.key == null)
                            pagingResult.initialLoad.postValue(Resource.error(errorMsg))

                        return LoadResult.Error(Throwable(errorMsg))
                    }
                }

                override fun getRefreshKey(state: PagingState<Int, T>): Int? {
                    return null
                }
            }
        }


        pagingResult.pagingDataLD = pager.liveData.cachedIn(viewModelScope)

        pagingResult.result = resultTypeLD

        pagingResultliveData.postValue(pagingResult)
    }

    open fun getNextPage(res: REPONSE_TYPE, items: List<T>, currentPage: Int): Int? {
        val nextPage = currentPage + 1
        Timber.e("nextPage $nextPage")
        return if (items.isNullOrEmpty()) null else nextPage
    }

    open fun getResult(
        res: REPONSE_TYPE,
        resultLD: MutableLiveData<RESULT_TYPE>?,
        params: PagingSource.LoadParams<Int>
    ) {
    }

    abstract fun getItems(res: REPONSE_TYPE): List<T>?


    abstract fun incrementPage()

    abstract fun getCurrentPage(): Int

    abstract suspend fun createCall(params: PagingSource.LoadParams<Int>): REPONSE_TYPE

    fun asLiveData() = pagingResultliveData

}