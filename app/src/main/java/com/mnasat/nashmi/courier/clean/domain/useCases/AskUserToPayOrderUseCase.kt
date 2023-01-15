package com.mnasat.nashmi.courier.clean.domain.useCases

import com.mnasat.nashmi.courier.data.repositories.orders.OrdersRepository
import javax.inject.Inject

class AskUserToPayOrderUseCase @Inject constructor(
    private val orderProcessRepo: OrdersRepository
) {

    suspend operator fun invoke(orderId: String) = orderProcessRepo.askUserToPayOrder(orderId)
}