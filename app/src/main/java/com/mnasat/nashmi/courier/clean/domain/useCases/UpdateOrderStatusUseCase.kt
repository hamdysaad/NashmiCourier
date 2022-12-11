package com.mnasat.nashmi.courier.clean.domain.useCases

import com.mnasat.nashmi.courier.data.repositories.orders.OrdersRepository
import com.mnasat.nashmi.courier.presentation.models.UpdateOrderStatusModel
import com.shgardi.network.NetworkResource
import javax.inject.Inject

class UpdateOrderStatusUseCase  @Inject constructor(private val orderProcessRepo: OrdersRepository) {

    operator fun invoke(
        updateOrderStatusModel: UpdateOrderStatusModel,
        callback: ((NetworkResource<String?>) -> Unit)? = null
    ) = orderProcessRepo.invokeOrderUpdateStatus(updateOrderStatusModel, callback)
}