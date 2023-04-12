package com.mnasat.nashmi.courier.domain.finance.loyalty.use_case

import com.shgardi.network.NetworkResource
import com.mnasat.nashmi.courier.domain.finance.loyalty.repository.LoyaltyRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class GetMyPointsUseCase @Inject constructor(
    private val repository: LoyaltyRepository,
) {
    operator fun invoke(dispatcher: CoroutineDispatcher = Dispatchers.IO) = flow {
        emit(NetworkResource.loading())
        emit(repository.getMyPoints())
    }.flowOn(dispatcher)

}