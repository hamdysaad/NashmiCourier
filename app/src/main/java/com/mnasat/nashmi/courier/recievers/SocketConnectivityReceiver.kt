package com.mnasat.nashmi.courier.recievers

import androidx.lifecycle.MutableLiveData
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager

class SocketConnectivityReceiver : BroadcastReceiver() {
    val isConnect: MutableLiveData<Boolean> = MutableLiveData()

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ConnectivityManager.CONNECTIVITY_ACTION) {
            isConnect.value = intent.getBooleanExtra(ConnectivityManager.EXTRA_NO_CONNECTIVITY, false)
        }
    }
}