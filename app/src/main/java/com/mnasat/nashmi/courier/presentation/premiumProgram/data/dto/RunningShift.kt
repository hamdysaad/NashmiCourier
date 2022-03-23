package com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto


import com.google.gson.annotations.SerializedName
import com.mnasat.nashmi.courier.presentation.assigning.AssigningLog
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.Name
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils

data class RunningShift(
    @SerializedName("city")
    var city: Name?,
    @SerializedName("governorate")
    var governorate: Name?,
    @SerializedName("percentageAcceptedOrder")
    var percentageAcceptedOrder: Double?,
    @SerializedName("shfitHour")
    var shfitHour: Int?,
    @SerializedName("timeFrom")
    var timeFrom: String? = "",
    @SerializedName("timeTo")
    var timeTo: String?,
    @SerializedName("totalAcceptedOrder")
    var totalAcceptedOrder: Int?,
    @SerializedName("totalOrder")
    var totalOrder: Int?,
    @SerializedName("zone")
    var zone: Name?,
    @SerializedName("zoneId")
    var zoneId: Int?,
    @SerializedName("isRunning")
    var isRunning: Boolean?
) {
    fun isUpcoming(): Boolean {
        val currentTime = DateUtils.getCurrentTime24().replace(":", "").toIntOrNull()
        val startShift = DateUtils.convertTo24Format(timeFrom).replace(":", "").toIntOrNull()
        return startShift ?: 0 > currentTime ?: 0
    }

    fun getTimeToStart(): Long {
        val currentTime = DateUtils.getCurrentTime24()
        val startShift = DateUtils.convertTo24Format(timeFrom)
        return DateUtils.getDiffTowTimes(startShift, currentTime)
    }
}