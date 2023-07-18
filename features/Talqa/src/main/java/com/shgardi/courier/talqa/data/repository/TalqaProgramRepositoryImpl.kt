package com.shgardi.courier.talqa.data.repository

import com.shgardi.courier.talqa.data.datasource.TalqaProgramDataSource
import com.shgardi.courier.talqa.data.models.TalqaMainResponse
import com.shgardi.courier.talqa.data.models.TalqaRunningShiftResponse
import com.shgardi.courier.talqa.data.models.TalqaShiftsResponse
import com.shgardi.network.NetworkResource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

internal class TalqaProgramRepositoryImpl(
    private val dataSource: TalqaProgramDataSource,
    private val dispatcher: CoroutineDispatcher
) : TalqaProgramRepository {

    override suspend fun getTalqaProgramShifts(programId: String): NetworkResource<TalqaShiftsResponse?> {
        return withContext(dispatcher) {
            dataSource.getTalqaProgramShifts(programId)
        }
    }

    override suspend fun getRunningShift(): NetworkResource<TalqaRunningShiftResponse> {
        return withContext(dispatcher) {
            dataSource.getRunningShift().map { it!! }
        }
    }

    override suspend fun getTalqaRunningProgram(): NetworkResource<TalqaMainResponse?>{
        return withContext(dispatcher){
            dataSource.getTalqaRunningProgram()
        }
    }
}