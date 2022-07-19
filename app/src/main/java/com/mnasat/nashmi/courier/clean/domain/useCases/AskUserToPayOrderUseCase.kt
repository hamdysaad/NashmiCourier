package com.mnasat.nashmi.courier.clean.domain.useCases

import com.mnasat.nashmi.courier.clean.domain.repositories.OrderProcessRepo
import org.koin.core.KoinComponent

class AskUserToPayOrderUseCase(private val orderProcessRepo: OrderProcessRepo) : KoinComponent {

    suspend operator fun invoke(orderId: String) = orderProcessRepo.askUserToPayOrder(orderId)
}