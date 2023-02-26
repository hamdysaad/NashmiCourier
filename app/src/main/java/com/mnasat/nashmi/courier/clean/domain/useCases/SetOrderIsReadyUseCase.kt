package com.mnasat.nashmi.courier.clean.domain.useCases

import com.mnasat.nashmi.courier.data.repositories.orders.OrdersRepository
import com.shgardi.network.NetworkResource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class GetCourierWaitingTimeUseCase @Inject constructor(private val ordersRepository: OrdersRepository) {

    operator fun invoke(
        dispatcher: CoroutineDispatcher = Dispatchers.Default
    ) = flow {
        emit(NetworkResource.loading())
        emit(ordersRepository.getCourierWaitingTime())
    }.flowOn(dispatcher)
}
