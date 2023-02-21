package com.mnasat.nashmi.courier.domain.reassign

import com.mnasat.nashmi.courier.data.reassign.models.CheckReassignResponse
import com.mnasat.nashmi.courier.data.reassign.models.CreateReassignResponse
import com.mnasat.nashmi.courier.data.reassign.models.DriverGeneralReasonsResponse
import com.mnasat.nashmi.courier.data.reassign.models.ReassignBody
import com.mnasat.nashmi.courier.data.reassign.repository.ReassignRepository
import com.shgardi.basecore.data.IoDispatcher
import com.shgardi.network.NetworkResource
import com.shgardi.network.startWithLoadingResult
import dagger.Reusable
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

@Reusable
class CreateReassignRequestUseCase @Inject constructor(
    private val reassignRepository: ReassignRepository,
) {

    suspend operator fun invoke(reassignBody:ReassignBody): Flow<NetworkResource<CreateReassignResponse?>> {
        return flow {
            emit(reassignRepository.createReassignRequest(reassignBody))
        }
    }
}

