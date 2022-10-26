package com.mnasat.nashmi.courier.clean.domain.useCases

import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.clean.domain.repositories.OrderProcessRepo
import com.mnasat.nashmi.courier.presentation.models.ShowUserConfirmedModel
import javax.inject.Inject

class ShowUserConfirmedModeUseCase  @Inject constructor(private val orderProcessRepo: OrderProcessRepo) {

    operator fun invoke(
        it: ShowUserConfirmedModel,
        callback: ((Resource<Boolean?>) -> Unit)? = null
    ) = orderProcessRepo.showUserConfirmedMode(it, callback)
}