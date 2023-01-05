package com.mnasat.nashmi.courier.domain.finance.loyalty.use_case

import com.shgardi.network.NetworkResource
import com.mnasat.nashmi.courier.domain.finance.loyalty.repository.LoyaltyRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class GetRedeemOptionsUseCase @Inject constructor(private val loyaltyRepository: LoyaltyRepository) {

    fun invoke(balance : String, dispatcher: CoroutineDispatcher = Dispatchers.IO) = flow {
        emit(NetworkResource.loading())
        val response = loyaltyRepository.getLoyaltySegments(balance)
        emit(response)
    }.flowOn(dispatcher)

}