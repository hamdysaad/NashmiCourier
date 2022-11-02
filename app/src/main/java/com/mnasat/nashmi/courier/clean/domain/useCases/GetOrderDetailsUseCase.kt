package com.mnasat.nashmi.courier.clean.domain.useCases

import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.clean.domain.repositories.OrderProcessRepo
import com.mnasat.nashmi.courier.presentation.models.OrderCancelReason
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import javax.inject.Inject

class GetOrderDetailsUseCase  @Inject constructor(private val orderProcessRepo: OrderProcessRepo)  {

    operator fun invoke(orderId: String?, callback: ((OrderModel?) -> Unit)? = null) =
        orderProcessRepo.getOrderDetails(orderId, callback)

    fun getCancellationReasons(orderType : Int, orderStatues:Int, callback: ((Resource<MutableList<OrderCancelReason>>) -> Unit)? = null) =
        orderProcessRepo.getCancelReasons(orderType,orderStatues,callback)



}