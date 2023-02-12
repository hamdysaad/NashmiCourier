package com.mnasat.nashmi.courier.clean.domain.useCases.base.socket.recievers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import androidx.lifecycle.MutableLiveData
import timber.log.Timber

class ConnectivityReceiver : BroadcastReceiver() {
    val isConnect: MutableLiveData<Boolean> = MutableLiveData()

    override fun onReceive(context: Context, intent: Intent) {
        Timber.e("onReceive")
        if (intent.action == ConnectivityAction) {
            isConnect.value =
                intent.getBooleanExtra(ConnectivityManager.EXTRA_NO_CONNECTIVITY, false)
        }
    }

    companion object {
        const val ConnectivityAction: String = "android.net.conn.CONNECTIVITY_CHANGE"
    }

}