package com.mnasat.nashmi.courier.clean.domain.useCases

import com.mnasat.nashmi.courier.data.repositories.orders.OrdersRepository
import com.mnasat.nashmi.courier.domain.models.requests.SetOrderIsReady
import com.shgardi.network.NetworkResource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class SetOrderIsReadyUseCase  @Inject constructor(private val orderProcessRepo: OrdersRepository) {

    operator fun invoke(
        setOrderIsReady: SetOrderIsReady,
        dispatcher: CoroutineDispatcher = Dispatchers.Default
    ) = flow {
        emit(NetworkResource.loading())
        emit(orderProcessRepo.setOrderIsReady(setOrderIsReady))
    }.flowOn(dispatcher)
}

/*
* class GetCourierWaitingTimeUseCase @Inject constructor(private val orderProcessRepo: OrderProcessRepo) {

    operator fun invoke(
        dispatcher: CoroutineDispatcher = Dispatchers.Default
    ) = flow {
        emit(Resource.loading())
        emit(orderProcessRepo.getCourierWaitingTime())
    }.flowOn(dispatcher)
}
* */