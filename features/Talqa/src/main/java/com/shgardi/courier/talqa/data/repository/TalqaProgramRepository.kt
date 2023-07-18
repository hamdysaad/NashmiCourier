package com.shgardi.courier.talqa.data.repository

import com.shgardi.courier.talqa.data.models.TalqaMainResponse
import com.shgardi.courier.talqa.data.models.TalqaRunningShiftResponse
import com.shgardi.courier.talqa.data.models.TalqaShiftsResponse
import com.shgardi.network.NetworkResource

interface TalqaProgramRepository {

    suspend fun getTalqaProgramShifts(programId: String): NetworkResource<TalqaShiftsResponse?>
    suspend fun getRunningShift(): NetworkResource<TalqaRunningShiftResponse>
    suspend fun getTalqaRunningProgram(): NetworkResource<TalqaMainResponse?>
}