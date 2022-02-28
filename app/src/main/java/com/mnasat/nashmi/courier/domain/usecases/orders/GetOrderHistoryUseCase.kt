package com.mnasat.nashmi.courier.domain.usecases.orders

import android.util.Log
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.data.orders.OrdersRepository
import com.mnasat.nashmi.courier.domain.AbstractPagingSource
import com.mnasat.nashmi.courier.presentation.orders.orders_history.ui_state.DataOrderHistoryItemUiState
import com.mnasat.nashmi.courier.presentation.orders.orders_history.ui_state.DateOrderHistoryItemUiState
import com.mnasat.nashmi.courier.presentation.orders.orders_history.ui_state.EmptyOrderHistoryItemUiState
import com.mnasat.nashmi.courier.presentation.orders.orders_history.ui_state.OrderHistoryItemUiState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import timber.log.Timber

class GetOrderHistoryUseCase(private val repoistory: OrdersRepository) {

    operator fun invoke(dispatcher: CoroutineDispatcher = Dispatchers.Default) =
        Pager(
            config = PagingConfig(pageSize = 10, enablePlaceholders = false),
            pagingSourceFactory = {
                object : AbstractPagingSource<OrderHistoryItemUiState>() {

                    override val startPageIndex: Int
                        get() = 1

                    override suspend fun fetchData(
                        PageIndex: Int,
                        PageSize: Int
                    ): List<OrderHistoryItemUiState> {
                        Log.e("fetchData", "fetchData: ")
                        val response = repoistory.getOrdersHistory(PageIndex, PageSize)

                        val items = mutableListOf<OrderHistoryItemUiState>()
                        val data = response.data
                        if (data.isNullOrEmpty() && PageIndex == 1) {
                            items.add(EmptyOrderHistoryItemUiState())
                            return items
                        }

                        //group by date
                        data?.groupBy { it.createdAt }
                            ?.forEach {

                                //Add Date item
                                it.key?.let { it1 -> DateOrderHistoryItemUiState(it1) }
                                    ?.let { it2 -> items.add(it2) }

                                //add items
                                items.addAll(it.value.map { DataOrderHistoryItemUiState(it) })
                            }

                        Timber.e("items $items")

                        return items
                    }

                }.getPagingSource()
            }
        ).flow.flowOn(dispatcher)


}