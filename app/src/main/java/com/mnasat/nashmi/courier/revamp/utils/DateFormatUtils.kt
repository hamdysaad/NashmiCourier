package com.mnasat.nashmi.courier.revamp.utils

import android.annotation.SuppressLint
import android.os.Build
import timber.log.Timber
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.chrono.HijrahChronology
import java.time.format.DateTimeFormatter
import java.util.*

object DateFormatUtils {

    private const val targetDateFormat  = "dd-MM-yyyy"
    private const val islamictargetDateFormat  = "EEEE  dd , MMM yyyy هـ"
    private const val normalTargetDateFormat  = "dd MMM , yyyy"
    private const val dataFormat  = "yyyy-MM-dd'T'HH:mm:ss+hh:mm"


    @SuppressLint("SimpleDateFormat")
    fun parseDate(dateString: String?, format: String? = null, targetFormat: String? = null): String? {

        try {

            val locale =  Locale("en")
            val date = SimpleDateFormat(format?: dataFormat , locale).parse(dateString).time

            val simpleDateFormat = SimpleDateFormat(targetFormat?: targetDateFormat , locale)
            val targetDateFormat = simpleDateFormat.format(date)

            return targetDateFormat
        } catch (ex: Exception) {
            ex.stackTrace
        }


        return dateString

    }

    fun getCurretnHijriDate(): String? {

        val date = Date() // Gregorian date
        val cl = Calendar.getInstance()
        cl.time = date

        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.O -> {
                val islamyDate =   HijrahChronology.INSTANCE.date(
                    LocalDate.of(
                        cl[Calendar.YEAR],
                        cl[Calendar.MONTH] + 1,
                        cl[Calendar.DATE]
                    ))

                return islamyDate.format(DateTimeFormatter.ofPattern(islamictargetDateFormat , Locale("ar")))

            }
            else -> {
                return null
            }
        }
    }

    fun getCurrentDate(): String? {
        try {
            val dateLong = Calendar.getInstance().timeInMillis

            val simpleDateFormat = SimpleDateFormat(normalTargetDateFormat ?: targetDateFormat , Locale("en"))
            val targetDateFormat = simpleDateFormat.format(dateLong)

            return targetDateFormat
        } catch (ex: Exception) {
            ex.stackTrace
        }

        return null
    }

    fun getCurrentTime(timeFormat: String): String {
       return Calendar.getInstance().let {
            "${it.get(Calendar.HOUR_OF_DAY)}:${it.get(Calendar.MINUTE)}"
        }
    }

    fun getTimeLong(time: String, timeFormat: String): Long? {

        try {

            val locale =  Locale("en")
            val date = SimpleDateFormat(timeFormat , locale).parse(time)?.let {
                Timber.e(it.toString())
                it.time
            }

           return date

        } catch (ex: Exception) {
            ex.stackTrace
        }

        return null
    }
}