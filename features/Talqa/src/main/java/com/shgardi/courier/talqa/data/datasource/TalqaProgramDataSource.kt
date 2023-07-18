package com.shgardi.courier.talqa.data.datasource

import com.shgardi.courier.talqa.data.models.TalqaMainResponse
import com.shgardi.courier.talqa.data.models.TalqaShiftsResponse
import com.shgardi.courier.talqa.data.network.TalqaApiService
import com.shgardi.network.NetworkResource
import com.shgardi.network.remoteDataLayerOf
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class TalqaProgramDataSource @Inject constructor(
    private val apiService: TalqaApiService,
    private val dispatchers: CoroutineDispatcher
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
}