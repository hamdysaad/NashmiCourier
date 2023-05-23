package com.mnasat.nashmi.courier.domain.notifyArriving

import com.mnasat.nashmi.courier.data.repositories.orders.OrdersRepository
import com.mnasat.nashmi.courier.presentation.models.UpdateOrderStatusModel
import com.shgardi.network.NetworkResource
import javax.inject.Inject

class NotifyArrivingToDropFor45minutesUseCase  @Inject constructor(private val ordersRepo: OrdersRepository) {

    operator fun invoke(
        notifyArrivingModel: NotifyArrivingModel,
        callback: ((NetworkResource<String?>) -> Unit)? = null
    ) = ordersRepo.notifyArrivingToDropFor45minutes(notifyArrivingModel, callback)
}