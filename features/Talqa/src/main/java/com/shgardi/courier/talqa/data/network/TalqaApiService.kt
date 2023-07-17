package com.shgardi.courier.talqa.data.network

import com.shgardi.courier.talqa.data.models.TalqaShiftsResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface TalqaApiService {

    @GET("/api/1/TalqaDriverProgram/GetTalqaDriverProgramDetails")
    suspend fun getTalqaShifts(@Query("id") id: String): TalqaShiftsResponse
}