package com.mnasat.nashmi.courier.clean.domain.useCases

import com.mnasat.nashmi.courier.data.repositories.orders.OrdersRepository
import com.mnasat.nashmi.courier.presentation.models.ShowUserConfirmedModel
import com.shgardi.network.NetworkResource
import javax.inject.Inject

class ShowUserConfirmedModeUseCase  @Inject constructor(private val orderProcessRepo: OrdersRepository) {

    operator fun invoke(
        it: ShowUserConfirmedModel,
        callback: ((NetworkResource<Boolean?>) -> Unit)? = null
    ) = orderProcessRepo.showUserConfirmedMode(it, callback)
}