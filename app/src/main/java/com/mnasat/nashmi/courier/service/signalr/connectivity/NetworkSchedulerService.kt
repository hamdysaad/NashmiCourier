package com.mnasat.nashmi.courier.service.signalr.connectivity

import android.app.Service
import android.app.job.JobParameters
import android.app.job.JobService
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.util.Log
import com.mnasat.nashmi.courier.service.signalr.connectivity.ConnectivityReceiver.ConnectivityReceiverListener

class NetworkSchedulerService : JobService(), ConnectivityReceiverListener {
    private var mConnectivityReceiver: ConnectivityReceiver? = null
    override fun onCreate() {
        super.onCreate()
        Log.i(TAG, "Service created")
        mConnectivityReceiver = ConnectivityReceiver(this)
    }

    /**
     * When the app's NetworkConnectionActivity is created, it starts this service. This is so that the
     * activity and this service can communicate back and forth. See "setUiCallback()"
     */
    override fun onStartCommand(intent: Intent, flags: Int, startId: Int): Int {
        Log.i(TAG, "onStartCommand")
        return Service.START_NOT_STICKY
    }

    override fun onStartJob(params: JobParameters): Boolean {
        Log.i(TAG, "onStartJob$mConnectivityReceiver")
        registerReceiver(mConnectivityReceiver, IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION))
        return true
    }

    override fun onStopJob(params: JobParameters): Boolean {
        try {
            Log.i(TAG, "onStopJob")
            unregisterReceiver(mConnectivityReceiver)
        }catch (e:Exception){

        }
        return true
    }

    override fun onNetworkConnectionChanged(isConnected: Boolean) {}

    companion object {
        private val TAG = NetworkSchedulerService::class.java.simpleName
    }
}