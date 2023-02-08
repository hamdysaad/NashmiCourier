package com.mnasat.nashmi.courier.domain.reassign

import com.mnasat.nashmi.courier.data.reassign.models.CheckReassignResponse
import com.mnasat.nashmi.courier.data.reassign.repository.ReassignRepository
import com.shgardi.network.NetworkResource
import dagger.Reusable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

@Reusable
class CheckReassignDriverUseCase @Inject constructor(
    private val reassignRepository: ReassignRepository,
) {

    suspend operator fun invoke(orderId: String?): Flow<NetworkResource<CheckReassignResponse?>> {
        return flow {
            emit(reassignRepository.checkDriverReassign(orderId))
        }
    }
}

