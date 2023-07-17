package com.shgardi.courier.talqa.data.models

import com.shgardi.network.AppBaseResponse

data class TalqaRunningShiftResponse(
    val response: Response?
) : AppBaseResponse() {

    data class Response(
        val programId: Long,
        val monthlySalary: Double,
        val talqaDriverProgramShift: RunningShift
    )

    data class RunningShift(
        val dayPrice: Double,
        val shiftHours: Int,
        val timeFrom: Long,
        val timeTo: Long,
        val zoneId: Long,
        val zoneName: Long,
    )
}