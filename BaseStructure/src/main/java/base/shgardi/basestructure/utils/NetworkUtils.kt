package base.shgardi.basestructure.utils

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkInfo
import base.shgardi.basestructure.R

fun isInternetConnected(context: Context): Boolean {
    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val activeNetwork: NetworkInfo? = cm.activeNetworkInfo
    return activeNetwork?.isConnected == true
}