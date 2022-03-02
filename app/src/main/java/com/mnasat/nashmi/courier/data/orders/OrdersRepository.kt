package com.mnasat.nashmi.courier.data.orders

import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.data.orders.order_history.OrderHistoryApiModel
import com.mnasat.nashmi.courier.domain.models.responses.OrderDetailsResponse
import kotlinx.coroutines.Deferred
import retrofit2.Response

interface OrdersRepository {
    fun getOrderDetailsAsync(orderId: String): Deferred<Response<OrderDetailsResponse?>>
    suspend fun getOrdersHistory(PageIndex: Int, PageSize: Int): Resource<List<OrderHistoryApiModel>>
}