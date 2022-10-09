package com.mnasat.nashmi.courier.domain.finance.loyalty.use_case

import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.domain.finance.loyalty.repository.LoyaltyRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class GetPointsSegmentsUseCase @Inject constructor(private val loyaltyRepository: LoyaltyRepository) {

    fun invoke(balance : String, dispatcher: CoroutineDispatcher = Dispatchers.IO) = flow {
        emit(Resource.loading())
        val response = loyaltyRepository.getLoyaltySegments(balance)
        emit(response)
    }.flowOn(dispatcher)

}