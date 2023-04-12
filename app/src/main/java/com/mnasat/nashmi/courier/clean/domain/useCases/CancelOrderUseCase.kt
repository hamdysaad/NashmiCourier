package com.mnasat.nashmi.courier.clean.domain.useCases

import com.mnasat.nashmi.courier.data.repositories.orders.OrdersRepository
import com.mnasat.nashmi.courier.domain.models.requests.CancelOrderModel
import com.shgardi.network.NetworkResource
import kotlinx.coroutines.Dispatchers
import javax.inject.Inject
import kotlin.coroutines.CoroutineContext

class CancelOrderUseCase  @Inject constructor(
    private val orderProcessRepo: OrdersRepository
    ) {

    suspend operator fun invoke(it: CancelOrderModel, coroutineContext: CoroutineContext = Dispatchers.Default) =
        orderProcessRepo.cancelOrderBySocket(it, coroutineContext)


    fun getCancelReasons(orderType: Int, orderStatues: Int) {
        orderProcessRepo.getCancelReasons(orderType, orderStatues)
    }
}