package com.mnasat.nashmi.courier.data.local.prefrences

import android.content.Context
import android.content.SharedPreferences
import com.google.common.reflect.TypeToken
import com.google.gson.Gson
import java.lang.reflect.Type

object MultipleOrderPrefs {
    private const val SHARED_PREF = "multipleOrderPrefs"
    private const val SHARED_UN_READ_MESSAGES = "unreadordersmessages"
    lateinit var sharedPreference: SharedPreferences

    lateinit var unReadChatOrders: HashMap<String, Int>
    fun init(context: Context) {
        sharedPreference = context.getSharedPreferences(SHARED_PREF, Context.MODE_PRIVATE)
    }

    fun getInvoicesFromSharedPrefs(): HashMap<String, Int> {
        if (!sharedPreference.getString(SHARED_UN_READ_MESSAGES, "").isNullOrEmpty()) {
            val type: Type = object : TypeToken<HashMap<String?, Int?>?>() {}.type
            return Gson().fromJson(sharedPreference.getString(SHARED_UN_READ_MESSAGES, ""), type)
        }
        return hashMapOf()
    }

    fun saveUnReadMessagesToSharedPrefs(items: HashMap<String, Int>) {
        val jsonString = Gson().toJson(items)
        val editor = sharedPreference.edit()
        editor.apply()
        editor.putString(SHARED_UN_READ_MESSAGES, jsonString)
        editor.commit()
    }

    fun addItemToMap(orderId: String) {
        unReadChatOrders = getInvoicesFromSharedPrefs()
        val count :Int = unReadChatOrders[orderId] ?:0
        unReadChatOrders.remove(orderId)
        unReadChatOrders[orderId] = count.plus(1)
        saveUnReadMessagesToSharedPrefs(unReadChatOrders)
        unReadChatOrders.clear()
    }

    fun removeItemFromMap(orderId: String)
    {
        unReadChatOrders = getInvoicesFromSharedPrefs()
        unReadChatOrders.remove(orderId)
    }

    fun clear() {
        sharedPreference.edit().clear().apply()
    }

}