package com.mnasat.nashmi.courier.clean.domain.useCases

import com.mnasat.nashmi.courier.data.repositories.orders.OrdersRepository
import com.mnasat.nashmi.courier.domain.models.requests.CancelOrderModel
import com.mnasat.nashmi.courier.domain.usecases.orders.OnOrderCancelledUseCase
import com.shgardi.network.NetworkResource
import javax.inject.Inject

class CancelOrderUseCase  @Inject constructor(
    private val orderProcessRepo: OrdersRepository
    ) {

    operator fun invoke(it: CancelOrderModel, callback: ((NetworkResource<Boolean?>) -> Unit)? = null) =
        orderProcessRepo.cancelOrderBySocket(it, callback)


    fun getCancelReasons(orderType: Int, orderStatues: Int) {
        orderProcessRepo.getCancelReasons(orderType, orderStatues)
    }
}