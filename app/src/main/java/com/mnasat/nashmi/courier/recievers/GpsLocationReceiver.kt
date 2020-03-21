package com.mnasat.nashmi.courier.recievers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.lifecycle.MutableLiveData
import com.mnasat.nashmi.courier.utilis.isLocationServiceEnabled


object GpsLocationReceiver : BroadcastReceiver() {
    val isGpsEnabled: MutableLiveData<Boolean> = MutableLiveData()

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action!!.matches("android.location.PROVIDERS_CHANGED".toRegex())) {
            isGpsEnabled.value = isLocationServiceEnabled(context)


        }
    }
}