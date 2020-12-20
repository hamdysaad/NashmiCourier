package com.mnasat.nashmi.courier.recievers

import androidx.lifecycle.MutableLiveData
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.ConnectivityManager.CONNECTIVITY_ACTION
import timber.log.Timber

class ConnectivityReceiver : BroadcastReceiver() {



    val isConnect: MutableLiveData<Boolean> = MutableLiveData()

    override fun onReceive(context: Context, intent: Intent) {

        Timber.e("onReceive")

        if (intent.action == ConnectivityAction) {
            isConnect.value = intent.getBooleanExtra(ConnectivityManager.EXTRA_NO_CONNECTIVITY, false)
        }
    }

    companion object{
        val ConnectivityAction: String? = /*CONNECTIVITY_ACTION */ "android.net.conn.CONNECTIVITY_CHANGE"
    }
}