package com.mnasat.nashmi.courier.domain.usecases.orders

import com.mnasat.nashmi.courier.data.repositories.orders.OrdersRepository
import com.mnasat.nashmi.courier.domain.models.responses.OrderDetailsResponse
import kotlinx.coroutines.Deferred
import retrofit2.Response

class GetOrderDetails(private val orderRepo: OrdersRepository) {

    operator fun invoke (orderId : String): Deferred<Response<OrderDetailsResponse?>> {
        return orderRepo.getOrderDetailsAsync(orderId)
    }

}