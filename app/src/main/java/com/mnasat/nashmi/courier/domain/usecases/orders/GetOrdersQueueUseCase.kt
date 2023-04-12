package com.mnasat.nashmi.courier.domain.usecases.orders

import base.shgardi.basestructure.gms_hms.ShgardiLatLng
import com.mnasat.nashmi.courier.data.repositories.orders.OrdersRepository
import com.mnasat.nashmi.courier.domain.models.requests.OrderQueueRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.CoroutineContext

@Singleton
class GetOrdersQueueUseCase @Inject constructor(private val repo: OrdersRepository) {


    suspend operator fun invoke(
        location: ShgardiLatLng,
        filter: Int,
        coroutineContext: CoroutineContext = Dispatchers.Default
    ) = withContext(coroutineContext) {
        repo.getOrderQueue(OrderQueueRequest(location, filter)).map { it?.response ?: emptyList() }
    }

}