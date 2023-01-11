package com.mnasat.nashmi.courier.domain.usecases.orders.running_order_details

import com.mnasat.nashmi.courier.data.repositories.orders.OrdersRepository
import com.mnasat.nashmi.courier.presentation.models.OrderCancelReason
import com.shgardi.network.NetworkResource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GetOrderDetailsUseCase  @Inject constructor(private val orderProcessRepo: OrdersRepository)  {

    suspend operator fun invoke(orderId: String?) = withContext(Dispatchers.Default) {
        orderProcessRepo.getOrderDetails(orderId)
    }

    fun getCancellationReasons(orderType : Int, orderStatues:Int, callback: ((NetworkResource<MutableList<OrderCancelReason>>) -> Unit)? = null) =
        orderProcessRepo.getCancelReasons(orderType,orderStatues,callback)



}