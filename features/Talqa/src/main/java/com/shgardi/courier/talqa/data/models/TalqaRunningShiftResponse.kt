package com.shgardi.courier.talqa.data.models

import android.os.Parcelable
import com.shgardi.network.AppBaseResponse
import kotlinx.parcelize.Parcelize

@Parcelize
data class TalqaRunningShiftResponse(
    val response: Shift?
) : AppBaseResponse(), Parcelable {

    @Parcelize
    data class Shift(
        val programId: Long,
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