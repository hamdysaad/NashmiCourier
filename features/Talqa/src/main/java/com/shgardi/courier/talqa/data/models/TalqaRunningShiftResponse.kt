package com.shgardi.courier.talqa.data.models

import android.os.Parcelable
import com.shgardi.network.AppBaseResponse
import kotlinx.parcelize.Parcelize

@Parcelize
data class TalqaRunningShiftResponse(
    val response: RunningShiftResponse?
) : AppBaseResponse(), Parcelable {

    @Parcelize
    data class RunningShiftResponse(
        val shiftId: Long,
        val monthlySalary: Double,
        val dayPrice: Double,
        val timeFrom: Long,
        val timeTo: Long,
        val zoneId: Long,
        val zoneName: String,
        val polygonReversed: List<List<Double>>
    ) : Parcelable

}