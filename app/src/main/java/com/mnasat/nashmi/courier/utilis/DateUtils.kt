package com.mnasat.nashmi.courier.utilis

import android.annotation.SuppressLint
import java.text.DateFormatSymbols
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.*


@SuppressLint("SimpleDateFormat")
fun convertDateToDay(currentDate: String): String {
    var date = currentDate
    var spf = SimpleDateFormat("yyyy-MM-DD'T'hh:mm:ss")
    val newDate = spf.parse(date)
    spf = SimpleDateFormat("DD")
    date = spf.format(newDate)
    return date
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

fun String.toTime(): String {
    val splitDateArr = this.split("+")
    return convertDateToHour(splitDateArr[0])
}

fun convertDateToHour(currentDate: String): String {
    var date = currentDate
    var spf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS", Locale.getDefault())
    spf.timeZone = TimeZone.getTimeZone("UTC")
    val newDate = spf.parse(date)

    spf = SimpleDateFormat("hh:mm", Locale.getDefault())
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

@SuppressLint("SimpleDateFormat")
fun convertDateToMonth(currentDate: String): String {
    val validDate = extractDate(currentDate)
    val format1 = SimpleDateFormat("yyyy-MM-dd")
    val date = format1.parse(validDate)
    val formated = SimpleDateFormat("MMM").format(date)
    val month = formated
    return month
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
    val dateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS",
            Locale.getDefault())
    dateFormat.timeZone = TimeZone.getDefault()  // IMP !!!
    return try {
        dateFormat.parse(this)
    } catch (e: ParseException) {
        null
    }
}

/** Converting from Date to String**/
fun Date.getStringTimeStampWithDate(): String {
    val dateFormat = SimpleDateFormat("hh:mm a",
            Locale.getDefault())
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
    var output: String? = null
    val date: Date? = null
    val params = split("T".toRegex()).toTypedArray()
    var paramDate = params[0]

    val sdfDate = SimpleDateFormat("E dd MMM yyyy")
//    val formatter2 = SimpleDateFormat("dd-MM-yyyy")
    val formatter2 = SimpleDateFormat("yyyy-MM-dd")
    val date1: Date = formatter2.parse(paramDate)
    paramDate = sdfDate.format(date1)
    val  millisToAdd = 7_200_000; //two hours


    val paramTime = params[1]
    val params2 = paramTime.split("\\.".toRegex()).toTypedArray()
    var finalTime = ""
    if (params2.size > 0) {
        finalTime = params2[0]
        val sdf = SimpleDateFormat("h:mm:ss")
//        val sdf = SimpleDateFormat("hh:mm aa")
        try {
            val date3 = sdf.parse(finalTime)
            date3.time = date3.time + millisToAdd;

            //new format
            val sdf2 = SimpleDateFormat("hh:mm aa")
            //formatting the given time to new format with AM/PM
            println("Given time in AM/PM: " + sdf2.format(date3))
            output = sdf2.format(date3)
        } catch (e: ParseException) {
            e.printStackTrace()
        }
    }
    return "$output   $paramDate"
}
