package com.shgardi.courier.talqa.domain

import com.shgardi.basecore.data.IoDispatcher
import com.shgardi.courier.talqa.data.models.TalqaRunningShiftResponse
import com.shgardi.courier.talqa.data.repository.TalqaProgramRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GetTalqaRunningShiftUseCase @Inject constructor(
    private val repository: TalqaProgramRepository,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) {
    suspend fun invoke(): TalqaRunningShiftResponse? {
        return withContext(dispatcher) {
            repository.getRunningShift().data
        }
    }

}