package com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto


import com.google.gson.annotations.SerializedName
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.Name
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils
import timber.log.Timber

data class RunningShift(
    @SerializedName("city")
    var city: Name?,
    @SerializedName("governorate")
    var governorate: Name?,
    @SerializedName("percentageAcceptedOrder")
    var percentageAcceptedOrder: Double?,
    @SerializedName("guaranteeAmount")
    var guaranteeAmount: Double?,
    @SerializedName("shfitHour")
    var shfitHour: Int?,
    @SerializedName("timeFrom")
    var timeFrom: String? = "",
    @SerializedName("timeTo")
    var timeTo: String?,
    @SerializedName("timeDateFrom")
    var timeDateFrom: String? = "",
    @SerializedName("timeDateTo")
    var timeDateTo: String?,
    @SerializedName("totalAcceptedOrder")
    var totalAcceptedOrder: Int?,
    @SerializedName("totalOrder")
    var totalOrder: Int?,
    @SerializedName("guaranteeDays")
    var guaranteeDays: Int?,
    @SerializedName("currentRunningDay")
    var currentRunningDay: Int?,
    @SerializedName("zone")
    var zone: Name?,
    @SerializedName("zoneId")
    var zoneId: Int?,
    @SerializedName("isRunning")
    var isRunning: Boolean?
) {
    fun isUpcoming(): Boolean {
        return getStartTimeAsInt() > DateUtils.getCurrentTimeAsInt()
    }

    fun getStartTimeAsInt(): Int {
        return DateUtils.convertTo24Format(timeFrom).replace(":", "").toIntOrNull() ?: 0
    }

    private fun getEndTimeAsInt(): Int {
        return DateUtils.convertTo24Format(timeTo).replace(":", "").toIntOrNull() ?: 0
    }

    fun getRemainingMinutesToShiftStart(): Long {
        val currentTime = DateUtils.getCurrentTime24().split(":")
        val startShiftTime = DateUtils.convertTo24Format(timeFrom).split(":")
        val remainingHours =
            (startShiftTime[0].toIntOrNull() ?: 0) - (currentTime[0].toIntOrNull() ?: 0)
        val remainingMinutes = 60 - (currentTime[1].toIntOrNull() ?: 0)
        val totalRemainingMinutes = (remainingHours - 1) * 60 + remainingMinutes
        Timber.d("getRemainingMinutesToShiftStart: remainingHours ${remainingHours.toLong()}")
        Timber.d("getRemainingMinutesToShiftStart: totalRemainingMinutes ${totalRemainingMinutes.toLong()}")
        return (totalRemainingMinutes).toLong()
    }

    private fun isShiftFinished(): Boolean {
        return getEndTimeAsInt() < DateUtils.getCurrentTimeAsInt()
    }

    private fun isShiftStarted(): Boolean {
        return getStartTimeAsInt() <= DateUtils.getCurrentTimeAsInt()
    }

    fun isRunning(): Boolean {
        return isRunning == true && !isShiftFinished() //&& isShiftStarted()
    }

}