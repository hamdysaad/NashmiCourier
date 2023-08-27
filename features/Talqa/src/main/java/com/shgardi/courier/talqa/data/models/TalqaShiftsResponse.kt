package com.shgardi.courier.talqa.data.models

import com.shgardi.network.AppBaseResponse

data class TalqaShiftsResponse(
    val response: TalqaResponse
): AppBaseResponse()

data class TalqaResponse(
    val endDate: Long,
    val startDate: Long,
    val talqaDriverProgramShifts: List<TalqaDriverProgramShift>
)