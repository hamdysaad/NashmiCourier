package com.shgardi.courier.talqa.data.network

import com.shgardi.courier.talqa.data.models.TalqaMainResponse
import com.shgardi.courier.talqa.data.models.TalqaRunningShiftResponse
import com.shgardi.courier.talqa.data.models.TalqaShiftsResponse
import com.shgardi.courier.talqa.data.models.TalqaStatisticsResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface TalqaApiService {

    @GET(GET_TALQA_SHIFTS_LISTS)
    suspend fun getTalqaShifts(@Query("id") id: String): TalqaShiftsResponse

    @GET(GET_RUNNING_SHIFT)
    suspend fun getRunningShift(): TalqaRunningShiftResponse

    @GET(GET_RUNNING_PROGRAM)
    suspend fun getTalqaRunningProgram(): TalqaMainResponse

    @GET(GET_SHIFT_STATISTICS)
    suspend fun getShiftStatistics(@Query("id") id: Int): TalqaStatisticsResponse

    companion object{
        const val GET_TALQA_SHIFTS_LISTS = "logistics/api/1/TalqaDriverProgram/GetTalqaDriverProgramDetails"
        const val GET_RUNNING_SHIFT = "logistics/api/1/TalqaDriverProgram/GetRuningTalqaProgramSHift"
        const val GET_RUNNING_PROGRAM = "logistics/api/1/TalqaDriverProgram/GetRuningTalqaProgramForDriver"
        const val GET_SHIFT_STATISTICS = "logistics/api/1/TalqaDriverProgram/GetTalqaProgramShiftStatistics"
    }
}