package com.mnasat.nashmi.courier.clean.domain.useCases

import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.clean.domain.repositories.OrderProcessRepo
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class GetCourierWaitingTimeUseCase @Inject constructor(private val orderProcessRepo: OrderProcessRepo) {

    operator fun invoke(
        dispatcher: CoroutineDispatcher = Dispatchers.Default
    ) = flow {
        emit(Resource.loading())
        emit(orderProcessRepo.getCourierWaitingTime())
    }.flowOn(dispatcher)
}