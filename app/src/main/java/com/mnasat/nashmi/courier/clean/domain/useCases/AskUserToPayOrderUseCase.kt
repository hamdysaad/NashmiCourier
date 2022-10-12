package com.mnasat.nashmi.courier.clean.domain.useCases

import com.mnasat.nashmi.courier.clean.domain.repositories.OrderProcessRepo
import javax.inject.Inject

class AskUserToPayOrderUseCase @Inject constructor(
    private val orderProcessRepo: OrderProcessRepo
) {

    suspend operator fun invoke(orderId: String) = orderProcessRepo.askUserToPayOrder(orderId)
}