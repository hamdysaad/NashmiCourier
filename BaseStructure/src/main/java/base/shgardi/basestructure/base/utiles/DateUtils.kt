package base.shgardi.basestructure.base.utiles

import android.annotation.SuppressLint
import android.util.Log
import java.text.DateFormat
import java.text.DateFormatSymbols
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.*

object DateUtils {


    @SuppressLint("SimpleDateFormat")
    fun convertDateToDay(currentDate: String): String {
        var date = currentDate
        var spf = SimpleDateFormat("yyyy-MM-DD'T'hh:mm:ss")
        spf.timeZone = TimeZone.getTimeZone("GMT")
        val newDate = spf.parse(date)
        spf = SimpleDateFormat("DD")
        date = spf.format(newDate)
        return date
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
        if (this.isEmpty()) return ""
        val splitDateArr = this.split("+")
        val dateDay = extractDate(splitDateArr[0])
        return convertDateToHour(splitDateArr[0]) + ", " + dateDay
    }

    fun String.toTime(): String {
        val splitDateArr = this.split("+")
        return convertDateToHour(splitDateArr[0])
    }

    fun convertDateToHour(currentDate: String): String {
        var date = currentDate
        var spf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS", Locale.getDefault())
        spf.timeZone = TimeZone.getTimeZone("UTC")
        val newDate = spf.parse(date)

        spf = SimpleDateFormat("hh:mm:ss", Locale.getDefault())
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

    fun extractDateToNewFormat(currentDate: String): String {
        var date = currentDate
        try {
            var spf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS", Locale.US)
            val newDate = spf.parse(date)
            spf = SimpleDateFormat("dd/MM/yyyy", Locale.US)
            date = spf.format(newDate)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return date
    }

    //TODO test it
    fun extractDateAndTimeWithTargetFormat(createdAt: String, targetFormat: String): String {
        var result = createdAt
        return try {
            var spf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
            spf.timeZone = TimeZone.getTimeZone("UTC")
            val newDate = spf.parse(createdAt)
            spf.timeZone = Calendar.getInstance().timeZone
            spf = SimpleDateFormat(targetFormat, Locale.US)
            if (newDate != null)
                result = spf.format(newDate)
            result
        } catch (ex: Exception) {
            ex.printStackTrace()
            result
        }
    }


    fun extractTimeToNewFormat(currentDate: String): String {
        var date = currentDate
        try {
            var spf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
            val newDate = spf.parse(date)
            spf = SimpleDateFormat("HH:mm a", Locale.US)
            date = spf.format(newDate)
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return date
    }


    fun getTodayDate(): String {
        val todayDate = Calendar.getInstance().time
        val formatter = SimpleDateFormat("dd/MM/yyyy", Locale.US)
        val todayString = formatter.format(todayDate)
        return todayString
    }


    //TODO to be well tested (write unit testing for it)
    const val SERVER_FORMAT = "yyyy-MM-dd'T'HH:mm:ss"
    const val DATE_WITH_DASHES_FORMAT = "dd-MM-yyyy"
    const val TIME_24_FORMAT = "HH:mm"
    const val DATE_WITH_DASHES_AND_TIME_24_FORMAT = "dd-MM-yyyy HH:mm"
    const val DATE_WITH_SPLASHES_AND_TIME_24_FORMAT = "dd/MM/yyyy HH:mm"
    const val DATE_WITH_SPLASHED_FORMAT = "dd-MM-yyyy"

    fun convertDate(
        date: String,
        fromFormat: SimpleDateFormat,
        toFormat: SimpleDateFormat,
        whenParserErrorReturn: String = ""
    ): String {
        return try {
            val parsedServerDate = fromFormat.parse(date)
            toFormat.format(parsedServerDate!!)
        } catch (e: Exception) {
            e.printStackTrace()
            whenParserErrorReturn
        }
    }


    fun convertServerDateWithFormat(
        serverDateStr: String,
        format: SimpleDateFormat,
        whenParserErrorReturn: String = ""
    ): String {
        return convertDate(
            serverDateStr,
            defaultServerFormat(),
            format,
            whenParserErrorReturn
        )
    }

    fun simpleDateFormat(
        format: String,
        locale: Locale = Locale.ENGLISH,
        formatTimeZone: TimeZone = TimeZone.getDefault()
    ): SimpleDateFormat {
        return SimpleDateFormat(format, locale).apply {
            timeZone = formatTimeZone
        }
    }

    fun defaultServerFormat() =
        simpleDateFormat(format = SERVER_FORMAT, formatTimeZone = TimeZone.getTimeZone("UTC"))
    
    fun convertDateWithDayName(currentDate: String): String {
        var date = currentDate
        var spf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale(Locale.getDefault().language))
        spf.timeZone = TimeZone.getTimeZone("UTC")
        val newDate = spf.parse(date)
        spf = SimpleDateFormat("yyyy-MM-dd , hh:mm a", Locale(Locale.getDefault().language))
        spf.timeZone = TimeZone.getDefault()
        date = spf.format(newDate)
        return date
    }

}