package com.mnasat.nashmi.courier.notifications.huawei

import android.content.Context
import android.text.TextUtils
import com.huawei.agconnect.config.AGConnectServicesConfig
import com.huawei.hms.aaid.HmsInstanceId
import com.huawei.hms.common.ApiException
import timber.log.Timber


object HsmMessageUtils {
    fun getToken(context: Context?, callback: (String) -> Unit) {
        // Create a thread.
        object : Thread() {
            override fun run() {
                try {
                    // Obtain the app ID from the agconnect-service.json file.
                    val appId = AGConnectServicesConfig.fromContext(context).getString("client/app_id")

                    // Enter the token ID HCM.
                    val tokenScope = "HCM"
                    val token = HmsInstanceId.getInstance(context).getToken(appId, tokenScope) + "/fcmTokenProvider_2"
                    Timber.e("get token:$token")

                    // Check whether the token is empty.
                    if (!TextUtils.isEmpty(token)) {
                        sendRegTokenToServer(token)
                        callback(token)
                        return
                    }

                    callback("")

                } catch (e: ApiException) {
                    e.printStackTrace()
                    callback("")
                }
            }
        }.start()
    }

    private fun sendRegTokenToServer(token: String?) {
        Timber.i("sending token to server. token:$token")
    }

}