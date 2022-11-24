package com.mnasat.nashmi.courier.data.repositories.orders

import com.shgardi.network.NetworkResource
import com.mnasat.nashmi.courier.data.datasource.remote.orders.order_history_details.HistoryOrderDetails
import com.mnasat.nashmi.courier.data.datasource.remote.orders.order_history.OrderHistoryApiModel
import com.mnasat.nashmi.courier.domain.models.responses.OrderDetailsResponse
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.flow.Flow
import retrofit2.Response

interface OrdersRepository {
    fun getOrderDetailsAsync(orderId: String): Deferred<Response<OrderDetailsResponse?>>
    suspend fun getOrdersHistory(PageIndex: Int, PageSize: Int): NetworkResource<List<OrderHistoryApiModel>>
    suspend fun getHistoryOrderDetails(orderId: String): NetworkResource<HistoryOrderDetails?>
}