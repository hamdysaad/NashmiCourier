package com.mnasat.nashmi.courier.presentation.utiles

import androidx.lifecycle.MutableLiveData
import android.content.Context
import android.content.SharedPreferences
import android.net.ConnectivityManager
import android.net.NetworkInfo
import com.mnasat.nashmi.courier.R

fun isInternetConnected(context: Context): Boolean {

    val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
    val activeNetwork: NetworkInfo? = cm.activeNetworkInfo
    return activeNetwork?.isConnectedOrConnecting == true
}

fun checkInternet(context: Context): Boolean {
    if (!isInternetConnected(context)) {
        doToast(context, context.getString(R.string.no_internet_connection))
        return false
    }
    return true
}

fun saveTokenInsharedPreference(token: String, context: Context) {
    val sharedPreference: SharedPreferences = context.getSharedPreferences("USER_TOKEN", Context.MODE_PRIVATE)
    val editor = sharedPreference.edit()
    editor.remove("token")
    editor.commit()
    editor.putString("token", token)
    editor.commit()

}

fun getTokenFromsharedPreference(context: Context): String? {
    val sharedPreference: SharedPreferences = context.getSharedPreferences("USER_TOKEN", Context.MODE_PRIVATE)
    return sharedPreference.getString("token", "")
}

//extension function to initialize MutableLiveData
fun <T : Any?> MutableLiveData<T>.default(initialValue: T) = apply { setValue(initialValue) }