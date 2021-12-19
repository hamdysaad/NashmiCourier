package com.mnasat.nashmi.courier.data.remote.repositries

import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.domain.models.responses.OrderDetailsResponse
import com.mnasat.nashmi.courier.domain.repositries.OrderRepository
import kotlinx.coroutines.Deferred
import retrofit2.Response


class CourierProfileRepository(val apiService: ApiServices) : OrderRepository {

    override fun getOrderDetailsAsync(orderId: String): Deferred<Response<OrderDetailsResponse?>> {
        val map = HashMap<String, Any>()
        map["orderId"] = orderId
        return apiService.getOrderDetailsCallAsync(map)
    }

}
