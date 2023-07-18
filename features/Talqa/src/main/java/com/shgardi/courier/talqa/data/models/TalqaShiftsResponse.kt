package com.shgardi.courier.talqa.data.models

import com.shgardi.network.AppBaseResponse

data class TalqaShiftsResponse(
    val response: TalqaResponse
): AppBaseResponse()

data class TalqaResponse(
    val endDate: Int,
    val startDate: Int,
    val talqaDriverProgramShifts: List<TalqaDriverProgramShift>
)