package com.mnasat.nashmi.courier.domain.usecases.orders

import com.mnasat.nashmi.courier.domain.models.responses.OrderDetailsResponse
import com.mnasat.nashmi.courier.domain.repositries.OrderRepository
import kotlinx.coroutines.Deferred
import retrofit2.Response

class GetOrderDetails(private val orderRepo: OrderRepository) {

    operator fun invoke (orderId : String): Deferred<Response<OrderDetailsResponse?>> {
        return orderRepo.getOrderDetailsAsync(orderId)
    }

}