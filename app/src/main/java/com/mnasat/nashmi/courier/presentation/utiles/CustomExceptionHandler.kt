package com.mnasat.nashmi.courier.presentation.utiles

import android.os.Looper
import android.util.AndroidRuntimeException

fun setOnErrorFailedExceptionHandler() {
    val handler = android.os.Handler(Looper.getMainLooper())
    val uncaughtExceptionHandler = Thread.getDefaultUncaughtExceptionHandler()
    Thread.setDefaultUncaughtExceptionHandler { t, e ->

        if (e is AndroidRuntimeException) {
            android.util.Log.e("error", "DefaultUncaughtExceptionHandler", e)
            Looper.loop() // Revive main looper
        } else uncaughtExceptionHandler?.uncaughtException(t, e)/*&& e is a specific exception that needs treatment*/
    }
}