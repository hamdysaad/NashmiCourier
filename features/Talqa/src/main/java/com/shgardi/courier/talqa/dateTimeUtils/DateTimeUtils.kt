package com.shgardi.courier.talqa.dateTimeUtils

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.TimeUnit

object DateTimeUtils {

    private const val TAG = "DateTimeUtils"


    /**
     * Converting UTC timestamp(Milliseconds) to device timeZone(Milliseconds) timeStamp
     */
    fun convertUtcToDeviceTimeZone(utcTimeStamp: Long): Long {
        val offset: Int = TimeZone.getDefault().rawOffset + TimeZone.getDefault().dstSavings
        return utcTimeStamp + offset
    }

    /**
     * Converting device timeZone(Milliseconds) timeStamp to UTC timestamp(Milliseconds)
     */
    fun convertDeviceTimeZoneToUtc(utcTimeStamp: Long): Long {
        val offset: Int = TimeZone.getDefault().rawOffset + TimeZone.getDefault().dstSavings
        return utcTimeStamp - offset
    }

    /**
     * Format UTC timestamp(Milliseconds) to ${format} with device timeZone
     */
    fun format(utcTimeStamp: Long, format: String): String {
        return format(Date(utcTimeStamp), format)
    }

    /**
     * Format UTC Date to ${format} with device timeZone
     */
    fun format(utcDate: Date, format: String): String {
        return SimpleDateFormat(format, Locale.ENGLISH).format(utcDate)
    }


    fun formatCountDownTimerHMS(time: Long): String {
        val h = TimeUnit.MILLISECONDS.toHours(time)
        val m = TimeUnit.MILLISECONDS.toMinutes(time) - TimeUnit.HOURS.toMinutes(h)
        val s = TimeUnit.MILLISECONDS.toSeconds(time) - (TimeUnit.MINUTES.toSeconds(m) + TimeUnit.HOURS.toSeconds(h))
        return String.format(Locale.ENGLISH, "%02d:%02d:%02d", h, m, s)
    }

    fun formatCountDownTimerHM(time: Long): String {
        val h = TimeUnit.MILLISECONDS.toHours(time)
        val m = TimeUnit.MILLISECONDS.toMinutes(time) - TimeUnit.HOURS.toMinutes(h)
        return String.format(Locale.ENGLISH, "%02d : %02d", h, m)
    }

}


object DateFormats{
    const val TIME_HM_12 = "hh:mm a"
    const val DD_MONTH_YY = "dd MMMM, yyyy"
    const val DD_MM_YY = "dd-MM-yyyy"
    const val DAY_TIMESTAMP = 86340000
}