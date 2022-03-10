package com.mnasat.nashmi.courier.presentation.assigning

import android.annotation.SuppressLint
import android.util.Log

object AssigningLog {
    private const val tag = "Assigning"

    @SuppressLint("LogNotTimber")
    fun e(string: String?) {
        Log.e(tag, string ?: "")
    }
}