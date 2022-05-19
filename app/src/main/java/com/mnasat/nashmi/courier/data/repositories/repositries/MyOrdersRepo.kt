package com.mnasat.nashmi.courier.data.repositories.repositries

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.mnasat.nashmi.courier.data.remote.ApiManager
import com.mnasat.nashmi.courier.domain.AbstractPagingSource
import com.mnasat.nashmi.courier.domain.models.responses.OrderItem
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


    fun getOrderList(): Flow<PagingData<OrderItem>> {
        return Pager(
            config = PagingConfig(pageSize = 10, enablePlaceholders = false),
            pagingSourceFactory = {
                object : AbstractPagingSource<OrderItem>() {

                    override val startPageIndex: Int
                        get() = 1

                    override suspend fun fetchData(PageIndex: Int, PageSize: Int): List<OrderItem> {
                        val response =
                            ApiManager().networkInterface.getMyOrdersAsync(PageIndex, PageSize)
                                .await()
                        if (response.response?.orderItems != null) nextPage = false

                        return response.response?.orderItems ?: emptyList()
                    }

                    override fun hasNextPages(): Boolean {
                        return nextPage
                    }

                }.getPagingSource()
            }
        ).flow
    }


}