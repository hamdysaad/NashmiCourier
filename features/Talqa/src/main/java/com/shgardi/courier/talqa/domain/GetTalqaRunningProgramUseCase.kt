package com.shgardi.courier.talqa.domain

import com.shgardi.basecore.data.IoDispatcher
import com.shgardi.courier.talqa.data.models.TalqaMainResponse
import com.shgardi.courier.talqa.data.repository.TalqaProgramRepository
import com.shgardi.network.NetworkResource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class GetTalqaRunningProgramUseCase @Inject constructor(
    private val repository: TalqaProgramRepository,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) {
    suspend operator fun invoke(): Flow<NetworkResource<TalqaMainResponse?>> {
        return flow {
            emit(NetworkResource.loading())
            emit(repository.getTalqaRunningProgram())
        }.flowOn(dispatcher)
    }
}