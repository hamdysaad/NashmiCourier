package com.shgardi.courier.talqa.data.models

import com.shgardi.courier.talqa.main.TalqaMainUiState
import com.shgardi.network.AppBaseResponse

data class TalqaMainResponse(
    val response: TalqaMain
): AppBaseResponse()

data class TalqaMain(
    val endDate: Int,
    val monthlySalary: Int,
    val programId: Int?,
    val startDate: Int,
    val totalProgramSalary: Int
)