package com.shgardi.courier.talqa.domain

import com.shgardi.basecore.data.IoDispatcher
import com.shgardi.courier.talqa.data.models.TalqaShiftsResponse
import com.shgardi.courier.talqa.data.repository.TalqaProgramRepository
import com.shgardi.network.NetworkResource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GetDriverShiftsListUseCase @Inject constructor(
    private val repository: TalqaProgramRepository,
    @IoDispatcher private val dispatcher: CoroutineDispatcher
) {
    suspend fun invoke(programId: String): NetworkResource<TalqaShiftsResponse?> {
        return withContext(dispatcher) {
            repository.getTalqaProgramShifts(programId)
        }
    }
}