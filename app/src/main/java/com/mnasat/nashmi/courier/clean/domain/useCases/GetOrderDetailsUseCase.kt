package com.mnasat.nashmi.courier.clean.domain.useCases

import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.clean.domain.repositories.OrderProcessRepo
import com.mnasat.nashmi.courier.presentation.models.OrderCancelReason
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import org.koin.core.KoinComponent
import org.koin.core.inject

class GetOrderDetailsUseCase(private val orderProcessRepo: OrderProcessRepo) : KoinComponent {

    operator fun invoke(orderId: String?, callback: ((OrderModel?) -> Unit)? = null) =
        orderProcessRepo.getOrderDetails(orderId, callback)

    fun getCancellationReasons(orderType : Int, orderStatues:Int, callback: ((Resource<MutableList<OrderCancelReason>>) -> Unit)? = null) =
        orderProcessRepo.getCancelReasons(orderType,orderStatues,callback)



}