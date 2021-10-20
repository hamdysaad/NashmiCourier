package com.mnasat.nashmi.courier.domain.repositries

import com.mnasat.nashmi.courier.domain.models.responses.OrderDetailsResponse
import kotlinx.coroutines.Deferred
import retrofit2.Response

interface OrderRepository {
    fun getOrderDetailsAsync(orderId: String): Deferred<Response<OrderDetailsResponse?>>
}