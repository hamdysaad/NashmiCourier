package com.shgardi.courier.talqa.data.models

import com.shgardi.network.AppBaseResponse

data class TalqaMainResponse(
    val response: TalqaMain
): AppBaseResponse()

data class TalqaMain(
    val endDate: Long,
    val monthlySalary: Int,
    val programId: Int?,
    val startDate: Long,
    val totalProgramSalary: Int
)