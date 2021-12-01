package com.mnasat.nashmi.courier.clean.domain.useCases

import androidx.lifecycle.LiveData
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.clean.domain.repositories.OrderProcessRepo
import com.mnasat.nashmi.courier.presentation.models.ShowPartnerConfirmedModel
import org.koin.core.KoinComponent

class ShowPartnerConfirmedModeUseCase(private val orderProcessRepo: OrderProcessRepo) :
    KoinComponent {

    operator fun invoke(it: ShowPartnerConfirmedModel ,  callback: ((Resource<Boolean?>) -> Unit) ) = orderProcessRepo.showPartnerConfirmedMode(it , callback)
}