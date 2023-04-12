package com.mnasat.nashmi.courier.domain.finance.loyalty.use_case

import com.shgardi.network.NetworkResource
import com.mnasat.nashmi.courier.data.finance.loyalty.dto.redeempoint.RedeemPointRequest
import com.mnasat.nashmi.courier.domain.finance.loyalty.repository.LoyaltyRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class RedeemPointsUseCase @Inject constructor(private val loyaltyRepository: LoyaltyRepository) {

    fun invoke(
        segmentId: String,
        userPhone: String? = null,
        dispatcher: CoroutineDispatcher = Dispatchers.IO
    ) = flow {
        emit(NetworkResource.loading())
        emit(loyaltyRepository.redeemPoint(RedeemPointRequest(segmentId, userPhone)))
    }.flowOn(dispatcher)

}