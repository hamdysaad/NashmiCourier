package com.mnasat.nashmi.courier.fcm

import android.content.Context
import android.util.Log
import android.widget.Toast
import com.appizona.yehiahd.fastsave.FastSave
import com.google.android.gms.tasks.OnCompleteListener
import com.google.android.gms.tasks.OnSuccessListener
import com.google.firebase.iid.FirebaseInstanceId
import com.google.firebase.messaging.FirebaseMessaging
import com.mnasat.nashmi.courier.utilis.FIREBASE_TOKEN
import com.mnasat.nashmi.courier.utilis.PrefsUtils
import java.io.IOException
import java.util.*
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

object FCMManager {
    var FCMToken: String = ""
    var AR_TOPIC = "AllDriversArabic"
    var EN_TOPIC = "AllDriversEnglish"

    fun subscribeTopic(topic: String) {
        FirebaseMessaging.getInstance().subscribeToTopic(topic).addOnSuccessListener {

            Log.d("Push Notification","AllDriversEnglish")
        }
    }

    fun unSubscribeTopic(topic: String) {
        FirebaseMessaging.getInstance().unsubscribeFromTopic(topic)
    }

    fun prepareFCMToken(context: Context) {
        if (PrefsUtils.getFCMToken(context) == "") {
            FirebaseInstanceId.getInstance().instanceId
                    .addOnCompleteListener(OnCompleteListener { task ->
                        if (!task.isSuccessful) {
                            return@OnCompleteListener
                        }

                        // Get new Instance ID token
                        FCMToken = task.result?.token!!
                        PrefsUtils.saveFCMToken(context, FCMToken)
                        FastSave.getInstance().saveString(FIREBASE_TOKEN,FCMToken)

                    })
        }
    }



    suspend fun generateFCMToken(): String {
        return suspendCoroutine { continuation ->
            val savedFCMToken = FastSave.getInstance().getString(FIREBASE_TOKEN,"")
            if (savedFCMToken.isNotEmpty()) {
                continuation.resume(savedFCMToken)
                return@suspendCoroutine
            }
            FirebaseInstanceId.getInstance().instanceId
                    .addOnCompleteListener(OnCompleteListener { task ->
                        if (!task.isSuccessful) {
                            continuation.resume("")
                            return@OnCompleteListener
                        }

                        // Get new Instance ID accessToken
                        val fcmToken = task.result?.token!!
                        FastSave.getInstance().saveString(FIREBASE_TOKEN,fcmToken)
                        continuation.resume(fcmToken)
                    })
        }
    }



    /* fun prepareFCMToken(context: Context) {
         if (PrefsUtils.getFCMToken(context) == "") {
             FirebaseInstanceId.getInstance().instanceId
                     .addOnSuccessListener {
                         // Get new Instance ID token
                         FCMToken = it.token
                         PrefsUtils.saveFCMToken(context, FCMToken)

                     }
         }
     }*/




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
        Thread(Runnable {
            try {
                FirebaseInstanceId.getInstance().deleteInstanceId()
            } catch (e: IOException) {
                e.printStackTrace()
            }
        }).start()
    }


}