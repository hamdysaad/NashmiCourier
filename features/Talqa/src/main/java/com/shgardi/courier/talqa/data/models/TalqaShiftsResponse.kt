package com.shgardi.courier.talqa.data.models

import com.shgardi.network.AppBaseResponse

data class TalqaShiftsResponse(
    val endDate: String,
    val startDate: String,
    val talqaDriverProgramShifts: List<TalqaDriverProgramShift>
): AppBaseResponse()