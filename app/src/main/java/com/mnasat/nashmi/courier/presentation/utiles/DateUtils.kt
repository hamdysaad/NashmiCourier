package com.mnasat.nashmi.courier.presentation.utiles

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.reward.RewardTypes
import java.text.DateFormat
import java.text.DateFormatSymbols
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.*

object DateUtils {

    @SuppressLint("SimpleDateFormat")
    fun convertDateToDay(currentDate: String): String {
        var date = currentDate
        var spf = SimpleDateFormat("yyyy-MM-DD")
        spf.timeZone = TimeZone.getTimeZone("GMT")
        val newDate = spf.parse(date)
        spf = SimpleDateFormat("DD")
        date = spf.format(newDate)
        return date
    }

    fun getDateName(date: String? = null): String {
        var result = ""
        val day = date?.let { convertDateToDay(it) }
        val month = date?.let { convertDateToMonth(it) }
        val year = date?.let {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                convertDateToYear(it)
            } else {
                return date.split("T").first()
            }
        }
        result = day.plus(month).plus(",").plus(year)
        return result
    }

    @SuppressLint("SimpleDateFormat")
    fun convertDateToMonth(currentDate: String): String {
        val validDate = extractDate(currentDate)
        val format1 = SimpleDateFormat("yyyy-MM-dd")
        format1.timeZone = TimeZone.getTimeZone("GMT")
        val date = format1.parse(validDate)
        val formated = SimpleDateFormat("MMM").format(date)
        val month = formated
        return month
    }

    fun currentTimeMillis(): Long {
        return System.currentTimeMillis().toString().dropLast(3).toLong()
    }

    @SuppressLint("SimpleDateFormat")
    fun convertDateToMonthNum(currentDate: String): String {
        val validDate = extractDate(currentDate)
        val format1 = SimpleDateFormat("yyyy-MM-dd")
        format1.timeZone = TimeZone.getTimeZone("GMT")
        val date = format1.parse(validDate)
        val formated = SimpleDateFormat("MM").format(date)
        val month = formated
        return month
    }

    @RequiresApi(Build.VERSION_CODES.N)
    @SuppressLint("SimpleDateFormat", "NewApi")
    fun convertDateToYear(currentDate: String): String {
        val validDate = extractDate(currentDate)
        val format1 = SimpleDateFormat("yyyy-MM-dd")
        format1.timeZone = TimeZone.getTimeZone("GMT")
        val date = format1.parse(validDate)
        val formated = SimpleDateFormat("YYYY").format(date)
        val month = formated
        return month
    }


    fun Int.getMonthName(): String {
        return DateFormatSymbols().months[this - 1]
    }

    fun String.toTimeOnly(): String {
        val splitDateArr = this.split("+")
//    val dateDay = extractDate(splitDateArr[0])
        return convertDateToHour(splitDateArr[0])
//    + ", " + dateDay
    }


    fun String.toTimeDate(): String {
        val splitDateArr = this.split("+")
        val dateDay = extractDate(splitDateArr[0])
        return convertDateToHour(splitDateArr[0]) + ", " + dateDay
    }

    // time only
    fun String.toTime(withLocale: Locale = Locale.getDefault()): String {
        val splitDateArr = this.split("+")
        return convertDateToHour(splitDateArr[0], withLocale)
    }

    // 2022-02-03T00:00:00
    fun convertDateToHour(currentDate: String, withLocale: Locale = Locale.getDefault()): String {
        var date = currentDate
        var spf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
        spf.timeZone = TimeZone.getTimeZone("UTC")
        val newDate = spf.parse(date)

        spf = SimpleDateFormat("hh:mm", withLocale)
        spf.timeZone = TimeZone.getDefault()
        date = spf.format(newDate)
        return date
    }

    fun convertTo24TimeFormat(currentDate: String): String {
        var date = currentDate
        var spf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
        spf.timeZone = TimeZone.getTimeZone("UTC")
        val newDate = spf.parse(date)

        spf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        spf.timeZone = TimeZone.getDefault()
        date = spf.format(newDate)
        return date
    }


    fun convertDateWithDayName(currentDate: String): String {
        var date = currentDate
        var spf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale("en"))
        spf.timeZone = TimeZone.getTimeZone("UTC")
        val newDate = spf.parse(date)
        spf = SimpleDateFormat("MMM dd , yyyy hh:mm aa", Locale("en"))
        spf.timeZone = TimeZone.getDefault()
        date = spf.format(newDate)
        return date
    }

    fun convertDateWithDayMonth(currentDate: String): String {
        var date = currentDate
        var spf =
            SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale("en"))
        spf.timeZone = TimeZone.getTimeZone("UTC")
        val newDate = spf.parse(date)
        spf = SimpleDateFormat("dd MMM", Locale(getAppLanguage().substring(0, 2)))
        spf.timeZone = TimeZone.getDefault()
        date = spf.format(newDate)
        return date
    }

    fun extractDateFinal(): String {
        val todayDate = Calendar.getInstance().time
        val formatter = SimpleDateFormat("dd/MM/yyyy")
        val todayString = formatter.format(todayDate)
        return todayString
    }


    fun getCurrentYear(): Int {
        return Calendar.getInstance().get(Calendar.YEAR)
    }

    //2019-07-15T00:00:00"
    fun extractDate(date: String): String {
        val separated = date.split("T")
        return separated[0]
    }

    fun extractDate(date: String, char: String): String {
        val separated = date.split(char)
        return separated[0]
    }

    @SuppressLint("SimpleDateFormat")
    fun convertDateToDayOfWeek(date: String): String {
        val format1 = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val c = Calendar.getInstance()
        try {

            c.time = format1.parse(date)
        } catch (e: ParseException) {
            e.printStackTrace()
        }

        //  c.add(Calendar.DATE, -1)
        val format2 = SimpleDateFormat("EEEE")
        val day = format2.format(c.time)
        return day
    }

    /** Converting from String to Date **/
    fun String.getDateWithServerTimeStamp(): Date? {
        val dateFormat = SimpleDateFormat(
            "yyyy-MM-dd'T'HH:mm:ss.SSS",
            Locale.getDefault()
        )
        dateFormat.timeZone = TimeZone.getDefault()  // IMP !!!
        return try {
            dateFormat.parse(this)
        } catch (e: ParseException) {
            null
        }
    }

    /** Converting from Date to String**/
    fun Date.getStringTimeStampWithDate(): String {
        val dateFormat = SimpleDateFormat(
            "hh:mm a",
            Locale.getDefault()
        )
        dateFormat.timeZone = TimeZone.getDefault()
        return dateFormat.format(this)
    }

    fun String.toLocalTime(): String {
        return this.getDateWithServerTimeStamp()!!.getStringTimeStampWithDate()
    }

    fun String.toTimer(): String {
        return "00:$this"
    }

    fun String.formattingDateAndTime(): String? {
        var timeSection: String? = null
        val paramsDateAndTime = split("T".toRegex()).toTypedArray()
        var paramDate = paramsDateAndTime[0]
        val sdfDateExpected = SimpleDateFormat("E dd MMM yyyy")
        val sdfDateSource = SimpleDateFormat("yyyy-MM-dd")
        val parsedDate: Date = sdfDateSource.parse(paramDate)
        paramDate = sdfDateExpected.format(parsedDate)
        val paramTime = paramsDateAndTime[1]
        val paramTimeSplitted = paramTime.split("\\.".toRegex()).toTypedArray()
        var finalTime = ""
        if (paramTimeSplitted.isNotEmpty()) {
            finalTime = paramTimeSplitted[0]
            try {
                val utcFormat: DateFormat = SimpleDateFormat("hh:mm")
                utcFormat.timeZone = TimeZone.getTimeZone("GMT")
                val date = utcFormat.parse(finalTime)
                val deviceFormat: DateFormat = SimpleDateFormat("hh:mm")
                deviceFormat.timeZone = TimeZone.getDefault() //Device timezone
                timeSection = deviceFormat.format(date)
            } catch (e: ParseException) {
                e.printStackTrace()
            }
        }
        return "$timeSection   $paramDate"
    }

    @SuppressLint("SimpleDateFormat")
    fun extractDateToNewFormat(currentDate: String): String? {
        var date = currentDate
        Log.d("TestingDate ", "currentDate " + currentDate.toString())

        try {
            var spf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS", Locale.getDefault())
            val newDate = spf.parse(date)
            spf = SimpleDateFormat("dd/MM/yyyy")
            date = spf.format(newDate)
        } catch (e: Exception) {
            e.printStackTrace()

        }
        Log.d("TestingDate ", "result " + date.toString())

        return date

    }


    fun extractDateToNewFormatWithoutMilliSecond(currentDate: String): String {
        var date = currentDate

        try {
            var spf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
            val newDate = spf.parse(date)
            val pattern = if (Locale.getDefault().language == "en") "dd/MM/yyyy" else "yyyy/MM/dd"
            spf = SimpleDateFormat(pattern)
            date = spf.format(newDate)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return date
    }

    fun getTodayDate(): String {
        val todayDate = Calendar.getInstance().time
        val formatter = SimpleDateFormat("dd/MM/yyyy")
        val todayString = formatter.format(todayDate)
        return todayString
    }


    @SuppressLint("SimpleDateFormat")
    fun extractDateAndTime(createdAt: String?, targetFormat: String?): String? {
        try {
            var spf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
            spf.timeZone = TimeZone.getTimeZone("UTC")
            val newDate = spf.parse(createdAt)
            spf.timeZone = Calendar.getInstance().timeZone
            spf = SimpleDateFormat(targetFormat, Locale.US)
            return newDate?.let { spf.format(it) }
        } catch (ex: Exception) {
            ex.printStackTrace()
            return null
        }
    }

    fun getReminderTime(originalDate: String?, context: Context, policyTypeId: Int?): String {
        var rewardDate = originalDate
        if (policyTypeId == RewardTypes.DAILY.value)
            rewardDate = originalDate?.replaceAfter("T", "23:59:00")
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.ENGLISH)
        if (policyTypeId != RewardTypes.DAILY.value)
            sdf.timeZone = TimeZone.getTimeZone("utc")
        val endDate = sdf.parse(rewardDate)
        val currentDate = Calendar.getInstance(TimeZone.getDefault(), Locale.ENGLISH).time
        var different: Long = endDate.time - currentDate.time
        val secondsInMilli: Long = 1000
        val minutesInMilli = secondsInMilli * 60
        val hoursInMilli = minutesInMilli * 60
        val daysInMilli = hoursInMilli * 24

        val elapsedDays: Long = different / daysInMilli
        different %= daysInMilli

        val elapsedHours: Long = different / hoursInMilli
        different %= hoursInMilli

        val elapsedMinutes: Long = different / minutesInMilli
        different %= minutesInMilli

        val elapsedSeconds: Long = different / secondsInMilli

        return if (elapsedDays > 0)
            "$elapsedDays${context.getString(R.string._day)} : $elapsedHours${context.getString(R.string._hour)} : $elapsedMinutes${
                context.getString(
                    R.string._mints
                )
            } "
        else if (elapsedHours > 0)
            "$elapsedHours${context.getString(R.string._hour)} : $elapsedMinutes${
                context.getString(
                    R.string._mints
                )
            }"
        else
            "$elapsedMinutes${context.getString(R.string._mints)}"

    }

    //date only
    fun String.toLocalizedDate(): String {
        val dateStr = this.split("T").first().toString()
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(dateStr)
        val dateFormat = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault())
        return dateFormat.format(date)
    }

    fun convert24Hto12H(time: String): String {
        val localZone = TimeZone.getDefault()
        var inputFormat: DateFormat = SimpleDateFormat(
            "HH:mm",
            Locale.ENGLISH
        )

        var outputFormat: DateFormat = SimpleDateFormat(
            "hh:mm aa",
            Locale.ENGLISH
        )

        if (getAppLanguage() == "ar" || getAppLanguage() == "ar-SA") {
            inputFormat = SimpleDateFormat(
                "HH:mm",
                Locale("ar")
            )

            outputFormat = SimpleDateFormat(
                "hh:mm aa",
                Locale("ar")
            )
        }

        inputFormat.timeZone = localZone
        outputFormat.timeZone = TimeZone.getDefault()
        val dateInput = inputFormat.parse(time)

        return outputFormat.format(dateInput!!)
    }

    fun convert24Hto12HAr(time: String): String {
        val localZone = TimeZone.getDefault()
        val inputFormat: DateFormat = SimpleDateFormat(
            "HH:mm",
            Locale("ar")
        )
        inputFormat.timeZone = localZone
        val outputFormat: DateFormat = SimpleDateFormat(
            "hh:mm aa",
            Locale("ar")
        )
        outputFormat.timeZone = TimeZone.getDefault()
        val dateInput = inputFormat.parse(time)

        return outputFormat.format(dateInput!!)
    }

    fun convertTo24Format(inputTime: String?): String {
        return try {
            val displayFormat = SimpleDateFormat("HH:mm:ss", Locale.ENGLISH)
            val parseFormat = SimpleDateFormat("hh:mm a", Locale.ENGLISH)
            val date = parseFormat.parse(inputTime)
            displayFormat.format(date)
        } catch (e: java.lang.Exception) {
            "05:00 PM"
        }
    }

    fun convertTimeToDate(inputTime: String?, format : String = "yyyy-MM-dd'T'hh:mm:ss") = try {
        val parseFormat = SimpleDateFormat(format, Locale.ENGLISH)
        val date = parseFormat.parse(inputTime)
        date
    } catch (e: java.lang.Exception) {
        null
    }


    // return diff in milliseconds
    fun getDiffTowTimes(start: String?, end: String?): Long {
        val timeStart = SimpleDateFormat("HH:mm:ss", Locale.ENGLISH).parse(start)
        val calendarStart = Calendar.getInstance()
        calendarStart.time = timeStart

        val timeEnd = SimpleDateFormat("HH:mm:ss", Locale.ENGLISH).parse(end)
        val calendarEnd = Calendar.getInstance()
        calendarEnd.time = timeEnd
        calendarEnd.add(Calendar.DATE, 1)

        val diff = (calendarEnd.time).time - (calendarStart.time).time

        return diff
    }

    fun getCurrentTime24(): String {
        val df = SimpleDateFormat("HH:mm:ss", Locale.ENGLISH)
        return df.format(Calendar.getInstance().time)
    }



    //TODO to move next part to base module
    const val SERVER_FORMAT = "yyyy-MM-dd'T'HH:mm:ss"
    const val DATE_WITH_DASHES_FORMAT = "dd-MM-yyyy"
    const val TIME_24_FORMAT = "HH:mm"
    const val TIME_12_FORMAT = "hh:mm aa"
    const val DATE_WITH_DASHES_AND_TIME_24_FORMAT = "dd-MM-yyyy HH:mm"
    const val DATE_WITH_DASHES_AND_TIME_12_FORMAT = "dd-MM-yyyy hh:mm aa"
    const val DATE_WITH_SPLASHED_FORMAT = "dd-MM-yyyy"


    fun convertServerDateWithFormat(
        serverDateStr: String,
        format: SimpleDateFormat,
        timeZone: TimeZone = TimeZone.getDefault(),
        whenParserErrorReturn: String = ""
    ): String {
        return try {

            val serverFormat = simpleDateFormat(SERVER_FORMAT)
            serverFormat.timeZone = TimeZone.getTimeZone("UTC")

            val parsedServerDate = serverFormat.parse(serverDateStr)

            format.timeZone = timeZone

            format.format(parsedServerDate!!)
        } catch (e: Exception) {
            e.printStackTrace()
            whenParserErrorReturn
        }

    }

    fun simpleDateFormat(format: String, locale: Locale = Locale.ENGLISH): SimpleDateFormat =
        SimpleDateFormat(format, locale)


    fun getCurrentTimeAsInt(): Int {
        return getCurrentTime24().replace(":", "").toIntOrNull() ?: 0
    }

    fun extractDateWithLang(currentDate: String): String {
        var date = currentDate
        val pattern =
            if (Locale.getDefault().language == "ar" || Locale.getDefault().language == ARABIC_SAUDIA) "yyyy/MM/dd" else "dd/MM/yyyy"
        try {
            var spf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
            val newDate = spf.parse(date)
            spf = SimpleDateFormat(pattern, Locale.getDefault())
            date = spf.format(newDate)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return date

    }

    fun parseDateTime(dateTime: String, format: String): Long {
        return try {
            simpleDateFormat(format).parse(dateTime)?.time ?: 0
        } catch (e: Exception) {
            0
        }
    }

}