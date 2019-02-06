package com.mnasat.nashmi.courier.utilis

import android.annotation.SuppressLint
import android.content.Context
import android.telephony.TelephonyManager

@SuppressLint("MissingPermission", "HardwareIds")
fun getDeviceId(context: Context): String {
    val telephonyManager: TelephonyManager = (context.getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager?)!!
    return telephonyManager.deviceId

}

fun saveTokenInSheredPrefrence(token:String):String
{

    return ""
}