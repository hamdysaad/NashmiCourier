package com.mnasat.nashmi.courier.domain.reassign

import com.mnasat.nashmi.courier.data.reassign.models.DriverGeneralReasonsResponse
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
class GetReassignReasonsUseCase @Inject constructor(
    private val reassignRepository: ReassignRepository,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) {

    suspend operator fun invoke(): Flow<NetworkResource<List<DriverGeneralReasonsResponse.Reason>>> {
        return flow {
            emit(
                reassignRepository.getReassignGeneralReasons()
                    .map { list -> list.filter { it.isActive } })
        }.startWithLoadingResult().flowOn(dispatcher)
    }
}