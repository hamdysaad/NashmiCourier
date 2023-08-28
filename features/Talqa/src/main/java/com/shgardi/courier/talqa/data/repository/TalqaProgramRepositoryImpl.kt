package com.shgardi.courier.talqa.data.repository

import com.shgardi.courier.talqa.data.datasource.TalqaProgramDataSource
import com.shgardi.courier.talqa.data.models.TalqaMainResponse
import com.shgardi.courier.talqa.data.models.TalqaRunningShiftResponse
import com.shgardi.courier.talqa.data.models.TalqaStatisticsResponse
import com.shgardi.courier.talqa.data.models.TalqaShiftsResponse
import com.shgardi.network.NetworkResource
import com.shgardi.network.Status
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class TalqaProgramRepositoryImpl(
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
            val result = dataSource.getRunningShift().map { it!! }
            return@withContext if (result.status == Status.SUCCESS &&
                result.data != null &&
                //Check if the there is program id or not
                result.data?.response?.shiftId != null) {
                result
            } else NetworkResource.error()
        }
    }

    override suspend fun getTalqaRunningProgram(): NetworkResource<TalqaMainResponse?>{
        return withContext(dispatcher){
            dataSource.getTalqaRunningProgram()
        }
    }

    override suspend fun getTalqaStatistics(shiftId : Int): NetworkResource<TalqaStatisticsResponse?> {
        return withContext(dispatcher){
            dataSource.getStatistics(shiftId)
        }
    }
}