package com.mnasat.nashmi.courier.clean.domain.useCases

import androidx.lifecycle.LiveData
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.clean.domain.repositories.OrderProcessRepo
import com.mnasat.nashmi.courier.presentation.models.ShowPartnerConfirmedModel
import com.mnasat.nashmi.courier.presentation.models.ShowUserConfirmedModel
import org.koin.core.KoinComponent

class ShowUserConfirmedModeUseCase(private val orderProcessRepo: OrderProcessRepo) :
    KoinComponent {

    operator fun invoke(it: ShowUserConfirmedModel, callback: ((Resource<Boolean?>) -> Unit)? = null) = orderProcessRepo.showUserConfirmedMode(it,callback)
}