package com.mnasat.nashmi.courier.domain.finance.loyalty.use_case

import com.mnasat.nashmi.courier.domain.finance.loyalty.repository.LoyaltyRepository
import com.shgardi.network.NetworkResource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class GetLoyaltyFaqUseCase @Inject constructor(
    private val loyaltyRepository: LoyaltyRepository,
) {

    fun invoke(dispatcher: CoroutineDispatcher = Dispatchers.IO) = flow {
        emit(NetworkResource.loading())
        val result = loyaltyRepository.getFaq()
        emit(result)
    }.flowOn(dispatcher)

}