package com.mnasat.nashmi.courier.clean.domain.useCases

import com.shgardi.network.NetworkResource
import com.mnasat.nashmi.courier.clean.domain.repositories.OrderProcessRepo
import com.mnasat.nashmi.courier.presentation.models.OrderCancelReason
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GetOrderDetailsUseCase  @Inject constructor(private val orderProcessRepo: OrderProcessRepo)  {

    suspend operator fun invoke(orderId: String?) = withContext(Dispatchers.Default) {
        orderProcessRepo.getOrderDetails(orderId)
    }

    fun getCancellationReasons(orderType : Int, orderStatues:Int, callback: ((NetworkResource<MutableList<OrderCancelReason>>) -> Unit)? = null) =
        orderProcessRepo.getCancelReasons(orderType,orderStatues,callback)



}