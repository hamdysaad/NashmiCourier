package com.mnasat.nashmi.courier.clean.domain.useCases

import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.clean.domain.repositories.OrderProcessRepo
import com.mnasat.nashmi.courier.presentation.models.UpdateOrderStatusModel
import javax.inject.Inject

class UpdateOrderStatusUseCase  @Inject constructor(private val orderProcessRepo: OrderProcessRepo) {

    operator fun invoke(
        updateOrderStatusModel: UpdateOrderStatusModel,
        callback: ((Resource<String?>) -> Unit)? = null
    ) = orderProcessRepo.invokeOrderUpdateStatus(updateOrderStatusModel, callback)
}