package com.shgardi.courier.talqa.domain

import com.shgardi.basecore.data.IoDispatcher
import com.shgardi.courier.talqa.data.models.TalqaShiftsResponse
import com.shgardi.courier.talqa.data.repository.TalqaProgramRepository
import com.shgardi.network.NetworkResource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class GetDriverShiftsListUseCase @Inject constructor(
    private val repository: TalqaProgramRepository,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) {
    suspend operator fun invoke(programId: String): Flow<NetworkResource<TalqaShiftsResponse?>> {
        return flow {
            emit(NetworkResource.loading())
            emit(repository.getTalqaProgramShifts(programId))
        }.flowOn(dispatcher)
    }
}