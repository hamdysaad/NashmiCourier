package com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto


import com.google.gson.annotations.SerializedName
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.Name
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils
import timber.log.Timber
import java.util.Date
import java.util.concurrent.TimeUnit
import kotlin.math.ceil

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
    var timeDateFrom: String? = "", //"2023-06-25T23:00:00"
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
        val startDate = getStartDate()
        Timber.e("isUpcoming startDate $startDate")
        return getStartTime() > getCurrentTime()
    }

    private fun getCurrentTime() = Date().time

    private fun getStartDate() = DateUtils.convertTimeToDate(timeDateFrom)
    private fun getEndDate() =  DateUtils.convertTimeToDate(timeDateTo)

    fun getStartTime(): Long {
        val startDate = getStartDate()
        return startDate?.time ?: 0
    }

    private fun getEndTimeAsInt(): Long {
        return getEndDate()?.time ?: 0
    }

    fun getRemainingMinutesToShiftStart(): Long {
        val startTime = getStartTime()
        val currentDate = Date()
        val currentTime = currentDate.time
        val diff = startTime - currentTime
        val diffWithSeconds = TimeUnit.MILLISECONDS.toSeconds(diff)
        val diffWithMinutes = ceil(diffWithSeconds/60.0).toLong()
        Timber.e("getRemainingMinutesToShiftStart diffWithSeconds : $diffWithSeconds, diffWithMinutes = $diffWithMinutes")
        return diffWithMinutes
    }

    private fun isShiftFinished(): Boolean {
        return getEndTimeAsInt() < getCurrentTime()
    }

    private fun isShiftStarted(): Boolean {
        return getStartTime() <= getCurrentTime()
    }

    fun isRunning(): Boolean {
        return isRunning == true && !isShiftFinished() //&& isShiftStarted()
    }

}