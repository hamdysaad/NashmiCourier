package com.mnasat.nashmi.courier.data.source.repositries

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.mnasat.nashmi.courier.model.my_orders.Item
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.domain.AbstractPagingSource
import kotlinx.coroutines.flow.Flow


class MyOrdersRepo {

    private var repository: MyOrdersRepo? = null

    val instance: MyOrdersRepo?
        get() {
            if (repository == null) {
                repository = MyOrdersRepo()
            }
            return repository
        }


    fun getOrderList(): Flow<PagingData<Item>> {
        return Pager(
            config = PagingConfig(pageSize = 10, enablePlaceholders = false),
            pagingSourceFactory = {
                object : AbstractPagingSource<Item>() {

                    override val startPageIndex: Int
                        get() = 1

                    override suspend fun fetchData(PageIndex: Int, PageSize: Int): List<Item> {
                        val response =
                            ApiManager().networkInterface.getMyOrders(PageIndex, PageSize).await()
                        return response.body()?.response?.items!!
                    }

                }.getPagingSource()
            }
        ).flow
    }


}