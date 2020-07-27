package com.mnasat.nashmi.courier.service.signalr.connectivity

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.os.Build
import com.appizona.yehiahd.fastsave.FastSave
import com.mnasat.nashmi.courier.service.signalr.SignalRService
import com.mnasat.nashmi.courier.utilis.USER_ACCESS_TOKEN
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch


class ConnectivityReceiver internal constructor(private val mConnectivityReceiverListener: ConnectivityReceiverListener) : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        sendLocationConnectivityBroadCast(context, isConnected(context))
        mConnectivityReceiverListener.onNetworkConnectionChanged(isConnected(context))
//        val serviceIntent = Intent(context, SignalRService::class.java)
        if (isConnected(context)) {
            if (FastSave.getInstance().getString(USER_ACCESS_TOKEN, "") != "") {
                CoroutineScope(Dispatchers.IO).launch {
                    SignalRService.instance?.openSocket()
                }
            }
        } else {
            SignalRService.instance?.closeSocket()
        }
    }

    interface ConnectivityReceiverListener {
        fun onNetworkConnectionChanged(isConnected: Boolean)
    }

    companion object {
        var BROADCAST_NAME = "send_data_from_broadcast_to_activity"
        var IS_CONNECTIVITY = "is_connectivity"
        fun sendLocationConnectivityBroadCast(context: Context, connected: Boolean) {
            val local = Intent()
            local.action = BROADCAST_NAME
            local.putExtra(IS_CONNECTIVITY, connected)
            context.sendBroadcast(local)
        }

        fun isConnected(context: Context): Boolean {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val activeNetwork = cm.activeNetworkInfo
            return activeNetwork != null && activeNetwork.isConnectedOrConnecting
        }
    }

}