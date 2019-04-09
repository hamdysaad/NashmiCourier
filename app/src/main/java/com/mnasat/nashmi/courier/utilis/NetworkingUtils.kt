package com.mnasat.nashmi.courier.utilis

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkInfo

import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication

/**
 * Created by pentavalue on 4/17/2018.
 */

object NetworkingUtils {

    var TYPE_NOT_CONNECTED = 0
    /** A type which indicates that the device is connected via Wi-Fi  */
    var TYPE_WIFI = 1
    /** A type which indicates that the device is connected via Mobile Data  */
    var TYPE_MOBILE = 2

    /**
     * Indicates whether the device is connected to a network, doesn't
     * necessarily mean that Internet is present
     *
     * @return True if the device is connected, false otherwise
     */
    val isNetworkConnected: Boolean
        get() {
            val connectivity = NashmiApplication.instance!!.applicationContext
                    .getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            if (connectivity != null) {
                val info = connectivity.allNetworkInfo
                if (info != null)
                    for (i in info.indices)
                        if (info[i].state == NetworkInfo.State.CONNECTED) {
                            return true
                        }
            }
            return false
        }

    /**
     * Returns current state of the network as a type of these [
     * [NetworkingUtils.TYPE_MOBILE] or [NetworkingUtils.TYPE_WIFI]
     * or [NetworkingUtils.TYPE_NOT_CONNECTED] ]
     *
     * @return
     */
    val connectivityStatus: Int
        get() {
            val cm = NashmiApplication.instance
                    ?.getApplicationContext()?.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

            val activeNetwork = cm.activeNetworkInfo
            if (null != activeNetwork) {
                if (activeNetwork.type == ConnectivityManager.TYPE_WIFI)
                    return TYPE_WIFI

                if (activeNetwork.type == ConnectivityManager.TYPE_MOBILE)
                    return TYPE_MOBILE
            }
            return TYPE_NOT_CONNECTED
        }

}
