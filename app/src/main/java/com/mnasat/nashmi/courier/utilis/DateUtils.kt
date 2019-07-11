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