package com.mnasat.nashmi.courier.clean.domain.useCases

import androidx.lifecycle.LiveData
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.clean.domain.repositories.OrderProcessRepo
import com.mnasat.nashmi.courier.domain.models.requests.CancelOrderModel

class CancelOrderUseCase(private val orderProcessRepo: OrderProcessRepo) {

    operator fun invoke(it: CancelOrderModel): LiveData<Resource<Boolean?>> =
        orderProcessRepo.cancelOrderBySocket(it)


}