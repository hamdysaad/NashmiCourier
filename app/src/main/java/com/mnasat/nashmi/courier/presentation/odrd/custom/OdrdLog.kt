package com.mnasat.nashmi.courier.presentation.odrd.custom

import android.annotation.SuppressLint
import android.util.Log
import com.google.android.libraries.mapsplatform.transportation.driver.api.base.data.DriverContext
import com.google.gson.Gson

object OdrdLog {
    private const val tag = "OdrdLog"

    @SuppressLint("LogNotTimber")
    fun e(title: String, any: Any? = null) {
        Log.e(tag, message(title, any))
    }

    @SuppressLint("LogNotTimber")
    fun d(title: String, any: Any? = null) {
        Log.d(tag, message(title, any))
    }

    @SuppressLint("LogNotTimber")
    fun i(title: String, any: Any? = null) {
        Log.i(tag, "******** " + message(title, any))
    }

    @SuppressLint("LogNotTimber")
    fun fleetStatus(statusCode: DriverContext.StatusListener.StatusCode, statusMsg: String) {
        Log.d(tag, message("Fleet Location", "statusCode=$statusCode, statusMsg=$statusMsg"))
    }


    fun message(title: String, any: Any?): String {
        return try {
            title + Gson().toJson(any ?: "")
        } catch (e: Exception) {
            "failed to parse message"
        }

    }
}