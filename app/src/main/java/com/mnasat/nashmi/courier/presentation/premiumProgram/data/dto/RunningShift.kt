package com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto


import com.google.gson.annotations.SerializedName
import com.mnasat.nashmi.courier.presentation.assigning.AssigningLog
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.Name
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils
import java.text.SimpleDateFormat
import java.util.*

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

    fun getStartTimeAsInt(): Int {
        return DateUtils.convertTo24Format(timeFrom).replace(":", "").toIntOrNull() ?: 0
    }

    fun getTimeToStartInMinutes(): Long {
        val currentTime = DateUtils.getCurrentTime24().split(":")
        val startShift = DateUtils.convertTo24Format(timeFrom).split(":")
        val numberOfHours = (startShift[0].toIntOrNull() ?: 0) - (currentTime[0].toIntOrNull() ?: 0)
        val numberOfMinutes = 60 - (currentTime[1].toIntOrNull() ?: 0)
        val totalMinutes = (numberOfHours - 1) * 60 + numberOfMinutes
        return (totalMinutes).toLong()
    }

}