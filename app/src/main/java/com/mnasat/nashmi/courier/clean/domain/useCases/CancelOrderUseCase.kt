package com.mnasat.nashmi.courier.clean.domain.useCases

import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.clean.domain.repositories.OrderProcessRepo
import com.mnasat.nashmi.courier.domain.models.requests.CancelOrderModel
import javax.inject.Inject

class CancelOrderUseCase  @Inject constructor(private val orderProcessRepo: OrderProcessRepo) {

    operator fun invoke(it: CancelOrderModel, callback: ((Resource<Boolean?>) -> Unit)? = null) =
        orderProcessRepo.cancelOrderBySocket(it, callback)


    fun getCancelReasons(orderType: Int, orderStatues: Int) {
        orderProcessRepo.getCancelReasons(orderType, orderStatues)
    }
}