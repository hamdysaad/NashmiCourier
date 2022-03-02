package com.mnasat.nashmi.courier.data.remote.repositries

import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.domain.models.responses.OrderDetailsResponse
import com.mnasat.nashmi.courier.data.orders.OrdersRepository
import com.mnasat.nashmi.courier.data.orders.order_history.OrderHistoryApiModel
import kotlinx.coroutines.Deferred
import retrofit2.Response


class OrdersDataRepository(val apiService: ApiServices) : OrdersRepository {

    override fun getOrderDetailsAsync(orderId: String): Deferred<Response<OrderDetailsResponse?>> {
        val map = HashMap<String, Any>()
        map["orderId"] = orderId
        return apiService.getOrderDetailsCallAsync(map)
    }

    override suspend fun getOrdersHistory(
        PageIndex: Int,
        PageSize: Int
    ): Resource<List<OrderHistoryApiModel>> {
        TODO("Not yet implemented")
    }


}
