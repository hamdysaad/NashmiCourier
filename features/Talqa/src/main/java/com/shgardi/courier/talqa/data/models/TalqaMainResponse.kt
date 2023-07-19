package com.shgardi.courier.talqa.data.models

import com.shgardi.courier.talqa.main.TalqaMainUiState
import com.shgardi.network.AppBaseResponse

data class TalqaMainResponse(
    val response: TalqaMain
): AppBaseResponse()

data class TalqaMain(
    val endDate: Long,
    val monthlySalary: Double,
    val programId: Int?,
    val startDate: Long,
    val totalProgramSalary: Int
)