package com.mnasat.nashmi.courier.utilis

import android.annotation.SuppressLint
import java.text.SimpleDateFormat
import java.util.*

@SuppressLint("SimpleDateFormat")
fun convertDateToDay(currentDate : String) : String{
    var date = currentDate
    var spf = SimpleDateFormat("yyyy-MM-DD'T'hh:mm:ss")
    val newDate = spf.parse(date)
    spf = SimpleDateFormat("DD")
    date = spf.format(newDate)
    return date
}


@SuppressLint("SimpleDateFormat")
fun convertDateToMonth(currentDate : String) : String{
    var date = currentDate
    var spf = SimpleDateFormat("yyyy-MM-DD'T'hh:mm:ss")
    val newDate = spf.parse(date)
    spf = SimpleDateFormat("MMM")
    date = spf.format(newDate)
    return date
}

fun getCurrentYear() :Int{
   return Calendar.getInstance().get(Calendar.YEAR)
}

//2019-07-15T00:00:00"
fun extractDate(date: String) : String {
    val separated = date.split("T")
    return separated[0]
}

fun extractDate(date: String,char :String) : String {
    val separated = date.split(char)
    return separated[0]
}

@SuppressLint("SimpleDateFormat")
fun convertDateToDayOfWeek(date: String) : String{
    val format1 = SimpleDateFormat("yyyy-MM-DD")
    val dt1 = format1.parse(date)
    val format2 = SimpleDateFormat("EEEE")
    val day = format2.format(dt1)
    return day
}