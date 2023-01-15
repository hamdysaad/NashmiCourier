package com.mnasat.nashmi.courier.clean.domain.useCases

import com.mnasat.nashmi.courier.data.repositories.orders.OrdersRepository
import com.mnasat.nashmi.courier.presentation.models.ShowPartnerConfirmedModel
import com.shgardi.network.NetworkResource
import javax.inject.Inject

class ShowPartnerConfirmedModeUseCase  @Inject constructor(private val orderProcessRepo: OrdersRepository){

    operator fun invoke(it: ShowPartnerConfirmedModel ,  callback: ((NetworkResource<Boolean?>) -> Unit) ) = orderProcessRepo.showPartnerConfirmedMode(it , callback)
}