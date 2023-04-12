package com.mnasat.nashmi.courier.domain.usecases.orders.running_order_details

import com.mnasat.nashmi.courier.data.repositories.orders.OrdersRepository
import com.mnasat.nashmi.courier.presentation.models.OrderCancelReason
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.shgardi.basecore.data.IoDispatcher
import com.shgardi.network.NetworkResource
import com.shgardi.network.startWithLoadingResult
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GetOrderDetailsUseCase @Inject constructor(
    private val orderProcessRepo: OrdersRepository,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) {

    suspend operator fun invoke(orderId: String?) = withContext(Dispatchers.Default) {
        orderProcessRepo.getOrderDetails(orderId)
    }

    suspend fun invokeFlow(orderId: String): Flow<NetworkResource<OrderModel?>> {
        return flow {
            emit(orderProcessRepo.getOrderDetails(orderId))
        }.startWithLoadingResult().flowOn(dispatcher)
    }

    fun getCancellationReasons(
        orderType: Int,
        orderStatues: Int,
        callback: ((NetworkResource<MutableList<OrderCancelReason>>) -> Unit)? = null
    ) = orderProcessRepo.getCancelReasons(orderType, orderStatues, callback)


}