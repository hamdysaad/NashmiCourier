package com.shgardi.courier.talqa.data.datasource

import com.shgardi.courier.talqa.data.models.TalqaMainResponse
import com.shgardi.basecore.data.IoDispatcher
import com.shgardi.courier.talqa.data.models.TalqaRunningShiftResponse
import com.shgardi.courier.talqa.data.models.TalqaStatisticsResponse
import com.shgardi.courier.talqa.data.models.TalqaShiftsResponse
import com.shgardi.courier.talqa.data.network.TalqaApiService
import com.shgardi.network.NetworkResource
import com.shgardi.network.remoteDataLayerOf
import dagger.Reusable
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

@Reusable
class TalqaProgramDataSource @Inject constructor(
    private val apiService: TalqaApiService,
    @IoDispatcher private val dispatchers: CoroutineDispatcher
) {

    suspend fun getTalqaProgramShifts(programId: String): NetworkResource<TalqaShiftsResponse?>{
        return withContext(dispatchers){
            remoteDataLayerOf {
                apiService.getTalqaShifts(programId)
            }.run()
        }
    }
    suspend fun getTalqaRunningProgram(): NetworkResource<TalqaMainResponse?>{
        return withContext(dispatchers){
            remoteDataLayerOf {
                apiService.getTalqaRunningProgram()
            }.run()
        }
    }


    suspend fun getRunningShift(): NetworkResource<TalqaRunningShiftResponse?>{
        return withContext(dispatchers){
            remoteDataLayerOf {
                apiService.getRunningShift()
            }.run()
        }
    }

    suspend fun getStatistics(shiftId: Int):NetworkResource<TalqaStatisticsResponse?>{
        return withContext(dispatchers){
            remoteDataLayerOf {
                apiService.getShiftStatistics(shiftId)
            }.run()
        }
    }
}