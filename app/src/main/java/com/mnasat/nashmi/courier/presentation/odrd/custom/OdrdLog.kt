package com.mnasat.nashmi.courier.presentation.odrd.custom

import android.annotation.SuppressLint
import android.util.Log
import com.google.gson.Gson

object OdrdLog {
    private const val tag = "OdrdLog"

    @SuppressLint("LogNotTimber")
    fun e(title: String, any: Any? = null) {
        Log.e(tag, title + Gson().toJson(any ?: ""))
    }

    @SuppressLint("LogNotTimber")
    fun d(title: String, any: Any? = null) {
        Log.d(tag, title + Gson().toJson(any ?: "") )
    }

    @SuppressLint("LogNotTimber")
    fun i(title: String, any: Any? = null) {
        Log.i(tag, "******** " +title + Gson().toJson(any ?: ""))
    }
}