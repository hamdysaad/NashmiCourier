package com.mnasat.nashmi.courier.clean.domain.useCases

import androidx.lifecycle.LiveData
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.clean.domain.repositories.OrderProcessRepo
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.models.UpdateOrderStatusModel
import org.koin.core.KoinComponent

class UpdateOrderStatusUseCase(private val orderProcessRepo: OrderProcessRepo) : KoinComponent {

    operator fun invoke(updateOrderStatusModel: UpdateOrderStatusModel): LiveData<Resource<OrderModel?>> =
        orderProcessRepo.invokeOrderUpdateStatus(updateOrderStatusModel)
}