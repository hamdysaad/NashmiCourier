package com.mnasat.nashmi.courier.clean.domain.useCases

import com.mnasat.nashmi.courier.clean.domain.repositories.OrderProcessRepo
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import org.koin.core.KoinComponent
import org.koin.core.inject

class GetOrderDetailsUseCase(private val orderProcessRepo: OrderProcessRepo) : KoinComponent {

    operator fun invoke(orderId: String?, callback: ((OrderModel?) -> Unit)? = null) =
        orderProcessRepo.getOrderDetails(orderId, callback)
}