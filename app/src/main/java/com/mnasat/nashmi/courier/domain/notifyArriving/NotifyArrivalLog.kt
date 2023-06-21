package com.mnasat.nashmi.courier.domain.notifyArriving

import android.annotation.SuppressLint
import android.util.Log
import com.google.gson.Gson
import com.mnasat.nashmi.courier.domain.notifyArriving.arrival.BaseArrival


object NotifyArrivalLog {
    private const val tag = "notifyArrival"

    @SuppressLint("LogNotTimber")
    fun e(any: Any?) {
        Log.e(tag, Gson().toJson(any) ?: "")
    }

    @SuppressLint("LogNotTimber")
    fun e(title: String, any: Any?) {
        Log.e(tag, title + Gson().toJson(any))
    }

    @SuppressLint("LogNotTimber")
    fun str(str: String?) {
        Log.e(tag, str ?: "")
    }


}