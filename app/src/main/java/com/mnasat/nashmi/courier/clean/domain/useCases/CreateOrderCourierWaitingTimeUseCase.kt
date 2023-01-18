package com.mnasat.nashmi.courier.clean.domain.useCases

import com.mnasat.nashmi.courier.data.repositories.orders.OrdersRepository
import com.mnasat.nashmi.courier.domain.models.requests.CreateOrderCourierWaitingTimeRequestBody
import com.shgardi.network.NetworkResource

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class CreateOrderCourierWaitingTimeUseCase  @Inject constructor(private val ordersRepository: OrdersRepository) {

    operator fun invoke(
        createOrderCourierWaitingTimeRequestBody: CreateOrderCourierWaitingTimeRequestBody,
        dispatcher: CoroutineDispatcher = Dispatchers.Default
    ) = flow {
        emit(NetworkResource.loading())
        emit(ordersRepository.createOrderCourierWaitingTime(createOrderCourierWaitingTimeRequestBody))
    }.flowOn(dispatcher)
}