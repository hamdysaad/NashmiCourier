package com.mnasat.nashmi.courier.clean.domain.useCases

import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.clean.domain.repositories.OrderProcessRepo
import com.mnasat.nashmi.courier.domain.models.requests.SetOrderIsReady
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class SetOrderIsReadyUseCase  @Inject constructor(private val orderProcessRepo: OrderProcessRepo) {

    operator fun invoke(
        setOrderIsReady: SetOrderIsReady,
        dispatcher: CoroutineDispatcher = Dispatchers.Default
    ) = flow {
        emit(Resource.loading())
        emit(orderProcessRepo.setOrderIsReady(setOrderIsReady))
    }.flowOn(dispatcher)
}