package com.shgardi.courier.talqa.data.repository

import com.shgardi.courier.talqa.data.datasource.TalqaProgramDataSource
import com.shgardi.courier.talqa.data.models.TalqaMainResponse
import com.shgardi.courier.talqa.data.models.TalqaShiftsResponse
import com.shgardi.network.NetworkResource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class TalqaProgramRepository @Inject constructor(
    private val dataSource: TalqaProgramDataSource,
    private val dispatcher: CoroutineDispatcher
) {
    suspend fun getTalqaProgramShifts(programId: String): NetworkResource<TalqaShiftsResponse?>{
        return withContext(dispatcher){
            dataSource.getTalqaProgramShifts(programId)
        }
    }
    suspend fun getTalqaRunningProgram(): NetworkResource<TalqaMainResponse?>{
        return withContext(dispatcher){
            dataSource.getTalqaRunningProgram()
        }
    }
}