package com.mnasat.nashmi.courier.fcm

import android.content.Context
import android.util.Log
import base.shgardi.basestructure.huawei.HmsGmsUtil
import com.google.firebase.iid.FirebaseInstanceId
import com.huawei.agconnect.config.AGConnectServicesConfig
import com.huawei.hms.aaid.HmsInstanceId
import com.mnasat.nashmi.courier.huawei.HsmMessageUtils
import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication
import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication.Companion.context
import com.mnasat.nashmi.courier.utilis.checkInternet
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import org.koin.core.KoinComponent
import timber.log.Timber
import java.io.IOException
import java.util.*

object FCMManager : KoinComponent {
    var FCMToken: String = ""
    var AR_TOPIC = "AllDriversArabic"
    var EN_TOPIC = "AllDriversEnglish"


    fun subscribeTopic(topic: String) {
        MyFirebaseMessagingInstance.getInstance()?.subscribeToTopic(topic)?.addOnSuccessListener {

            Log.d("Push Notification", "AllDriversEnglish")
        }
    }

    fun unSubscribeTopic(topic: String) {
        MyFirebaseMessagingInstance.getInstance()?.unsubscribeFromTopic(topic)
    }

    fun prepareFCMToken(context: Context = NashmiApplication.context, callback: ((String) -> Unit)? = null) {

        if (!checkInternet(context)) {
            callback?.invoke("")
            return
        }

        when {
            HmsGmsUtil.isGmsAvailable(context) -> getGmsToken {

                GlobalScope.launch(Dispatchers.Main) { callback?.invoke(it) }
            }
            HmsGmsUtil.isHmsAvailable(context) -> getHmsToken(context) {
                GlobalScope.launch(Dispatchers.Main) { callback?.invoke(it) }

            }
            else -> GlobalScope.launch(Dispatchers.Main) { callback?.invoke("") }

        }
    }

    fun getGmsToken(callback: (String) -> Unit) {

        try {
            MyFirebaseMessagingInstance.getInstance()?.token?.addOnCompleteListener { task ->

                Timber.e("task.result ${task.result}")
                Timber.e("MyInstance ${MyFirebaseMessagingInstance.getInstance()}")
                Timber.e("MyInstance2 ${MyFirebaseMessagingInstance.getInstance()}")
                Timber.e("MyInstance3 ${MyFirebaseMessagingInstance.getInstance()}")

                if (!task.isSuccessful) {
                    callback.invoke("")
                    return@addOnCompleteListener
                }

                // Get new Instance ID accessToken
                val fcmToken = task.result ?: ""
                callback.invoke(fcmToken ?: "")
            }
        } catch (e: Exception) {
            callback.invoke("")
        }
    }

    private fun getHmsToken(context: Context, callback: (String) -> Unit) {

        try {
            HsmMessageUtils.getToken(context) {
                callback.invoke(it)
            }
        } catch (e: Exception) {
            callback.invoke("")
        }

    }

    fun subscribeMainTopic() {
        when (Locale.getDefault().language) {
            "en" -> {
                unSubscribeTopic(AR_TOPIC)
                subscribeTopic(EN_TOPIC)
            }
            else -> {
                unSubscribeTopic(EN_TOPIC)
                subscribeTopic(AR_TOPIC)
            }
        }

    }

    fun deleteFCMToken() {
        if (HmsGmsUtil.isGmsAvailable(context)) {
            Thread(Runnable {
                try {
                    FirebaseInstanceId.getInstance().deleteInstanceId()
                } catch (e: IOException) {
                    e.printStackTrace()
                }
            }).start()
        } else {
            Thread(Runnable {
                try {
                    HmsInstanceId.getInstance(context).deleteToken(AGConnectServicesConfig.fromContext(context).getString("client/app_id"), "HCM")
                } catch (e: IOException) {
                    e.printStackTrace()
                }
            }).start()
        }

    }


}




