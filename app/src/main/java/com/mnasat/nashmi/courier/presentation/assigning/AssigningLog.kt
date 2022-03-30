package com.mnasat.nashmi.courier.presentation.assigning

import android.annotation.SuppressLint
import android.util.Log
import com.google.gson.Gson

object AssigningLog {
    private const val tag = "Assigning"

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