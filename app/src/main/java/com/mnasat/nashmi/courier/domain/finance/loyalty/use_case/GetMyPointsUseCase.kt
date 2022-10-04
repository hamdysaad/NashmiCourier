package com.mnasat.nashmi.courier.domain.finance.loyalty.use_case

import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.domain.finance.loyalty.repository.LoyaltyRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class GetMyPointsUseCase(
    private val repository: LoyaltyRepository,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    operator fun invoke() = flow {
        emit(Resource.loading())
        emit(repository.getMyPoints())
    }.flowOn(dispatcher)

}