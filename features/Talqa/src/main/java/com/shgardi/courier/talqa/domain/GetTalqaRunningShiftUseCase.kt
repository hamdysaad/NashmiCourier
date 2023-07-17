package com.shgardi.courier.talqa.domain

import com.shgardi.basecore.data.IoDispatcher
import com.shgardi.courier.talqa.data.models.TalqaRunningShiftResponse
import com.shgardi.courier.talqa.data.repository.TalqaProgramRepository
import com.shgardi.network.NetworkResource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class GetTalqaRunningShiftUseCase @Inject constructor(
    private val isTalqaUseCase: CheckIsTalqaUseCase,
    private val repository: TalqaProgramRepository,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) {
    suspend fun invoke(): Flow<NetworkResource<TalqaRunningShiftResponse>> {
        return flow {
            if (isTalqaUseCase.invoke()) {
                emit(repository.getRunningShift())
            }
        }.flowOn(dispatcher)
    }

}