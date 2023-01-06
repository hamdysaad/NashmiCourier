package com.mnasat.nashmi.courier.clean.domain.useCases

import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.clean.domain.repositories.OrderProcessRepo
import com.mnasat.nashmi.courier.domain.models.requests.CreateOrderCourierWaitingTimeRequestBody
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class CreateOrderCourierWaitingTimeUseCase  @Inject constructor(private val orderProcessRepo: OrderProcessRepo) {

    operator fun invoke(
        createOrderCourierWaitingTimeRequestBody: CreateOrderCourierWaitingTimeRequestBody,
        dispatcher: CoroutineDispatcher = Dispatchers.Default
    ) = flow {
        emit(Resource.loading())
        emit(orderProcessRepo.createOrderCourierWaitingTime(createOrderCourierWaitingTimeRequestBody))
    }.flowOn(dispatcher)
}