package com.mnasat.nashmi.courier.data.repositories.orders

import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.data.datasource.remote.orders.order_history_details.HistoryOrderDetails
import com.mnasat.nashmi.courier.data.datasource.remote.orders.order_history.OrderHistoryApiModel
import com.mnasat.nashmi.courier.domain.models.responses.OrderDetailsResponse
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.flow.Flow
import retrofit2.Response

interface OrdersRepository {
    fun getOrderDetailsAsync(orderId: String): Deferred<Response<OrderDetailsResponse?>>
    suspend fun getOrdersHistory(PageIndex: Int, PageSize: Int): Resource<List<OrderHistoryApiModel>>
    suspend fun getHistoryOrderDetails(orderId: String): Resource<HistoryOrderDetails?>
}