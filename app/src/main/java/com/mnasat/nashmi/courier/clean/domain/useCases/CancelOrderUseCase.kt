package com.mnasat.nashmi.courier.clean.domain.useCases

import com.shgardi.network.NetworkResource
import com.mnasat.nashmi.courier.clean.domain.repositories.OrderProcessRepo
import com.mnasat.nashmi.courier.domain.models.requests.CancelOrderModel
import javax.inject.Inject

class CancelOrderUseCase  @Inject constructor(private val orderProcessRepo: OrderProcessRepo) {

    operator fun invoke(it: CancelOrderModel, callback: ((NetworkResource<Boolean?>) -> Unit)? = null) =
        orderProcessRepo.cancelOrderBySocket(it, callback)


    fun getCancelReasons(orderType: Int, orderStatues: Int) {
        orderProcessRepo.getCancelReasons(orderType, orderStatues)
    }
}