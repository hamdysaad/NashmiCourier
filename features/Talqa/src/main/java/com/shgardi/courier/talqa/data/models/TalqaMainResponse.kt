package com.shgardi.courier.talqa.data.models

import com.shgardi.network.AppBaseResponse

data class TalqaMainResponse(
    val response: Response?
): AppBaseResponse(){

    data class Response(
        val endDate: Long,
        val monthlySalary: Double,
        val programId: Long?,
        val startDate: Long,
        val totalProgramSalary: Double
    )

}

