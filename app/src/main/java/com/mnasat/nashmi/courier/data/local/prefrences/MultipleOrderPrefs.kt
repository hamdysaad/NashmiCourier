package com.mnasat.nashmi.courier.data.local.prefrences

import android.content.Context
import android.content.SharedPreferences
import com.google.common.reflect.TypeToken
import com.google.gson.Gson
import java.lang.reflect.Type
import java.util.*

object MultipleOrderPrefs {
    private const val SHARED_PREF = "multipleOrderPrefs"
    lateinit var sharedPreference: SharedPreferences

    fun init(context: Context) {
        sharedPreference = context.getSharedPreferences(SHARED_PREF, Context.MODE_PRIVATE)
    }

    fun getInvoicesFromSharedPrefs(): java.util.HashMap<String, Boolean> {
        if (!sharedPreference.getString("multipleInvoices", "").isNullOrEmpty()) {
            val type: Type = object : TypeToken<HashMap<String?, Boolean?>?>(){}.type
            return Gson().fromJson(sharedPreference.getString("multipleInvoices", ""), type)
        }
        return hashMapOf()
    }

    fun saveInvoicesToSharedPrefs(items: HashMap<String, Boolean>) {
        val jsonString = Gson().toJson(items)
        val editor = sharedPreference.edit()
        editor.apply()
        editor.putString("multipleInvoices", jsonString)
        editor.commit()
    }

    fun clear() {
        sharedPreference.edit().clear().apply()
    }

}