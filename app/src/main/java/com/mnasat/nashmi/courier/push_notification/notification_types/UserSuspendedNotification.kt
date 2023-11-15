package com.mnasat.nashmi.courier.push_notification.notification_types

import android.content.Context
import com.google.gson.Gson
import com.mnasat.nashmi.courier.clean.domain.useCases.base.NashmiApplication
import com.mnasat.nashmi.courier.domain.usecases.courierprofile.GetDriverStatusUseCase
import com.mnasat.nashmi.courier.presentation.authentication.suspension.CourierSuspensionActivity
import com.mnasat.nashmi.courier.presentation.home.main.MainActivity
import com.mnasat.nashmi.courier.presentation.splash.SplashActivity
import com.mnasat.nashmi.courier.presentation.utiles.launchActivityByPackage
import com.mnasat.nashmi.courier.push_notification.NotificationHandler
import com.mnasat.nashmi.courier.push_notification.Suspend
import com.mnasat.nashmi.courier.push_notification.sendNotification
import com.shgardi.basecore.pref.ProfilePref
import com.shgardi.basecore.pref.ShgardiAuthenticate
import com.shgardi.basecore.push_notification.ShgardiRemoteMessages

class UserSuspendedNotification(
    private val auth: ShgardiAuthenticate,
    private val profilePref: ProfilePref,
    private val getDriverStatusUseCase: GetDriverStatusUseCase
) : NotificationHandler {
    override fun handleNotification(context: Context, remoteMessage: ShgardiRemoteMessages) {
        try {
            sendNotification(context, remoteMessage)
            handleSuspend(remoteMessage, context)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun handleSuspend(remoteMessage: ShgardiRemoteMessages, context: Context) {

        if (remoteMessage.data.containsKey("Suspend")) {
            val isSuspended = remoteMessage.data["isSuspended"]?.toBoolean()
            isSuspended?.let { suspended ->

                profilePref.setUserInfo(profilePref.getUserInfo().apply {
                    this.isSuspended = suspended
                })

                if (auth.isLoggedIn()) {
                    val mCurrentActivity =
                        (context.applicationContext as NashmiApplication).mCurrentActivity
                    if (mCurrentActivity is SplashActivity) return
                    if (suspended) {
                        val objStr = remoteMessage.data["Suspend"]
                        val suspend = Gson().fromJson(objStr, Suspend::class.java)
                        if (suspend.isTempSuspenden) {
                            getDriverStatusUseCase.onTempSuspendFromNotificationListener(context)
                        } else {
                            CourierSuspensionActivity.start(
                                context = context, loggedIn = true
                            )
                        }
                    } else {
                        if ((mCurrentActivity is MainActivity).not()) {
                            if (NashmiApplication.isAppInForeground) MainActivity.start(context)
                            else launchActivityByPackage(context)
                        }
                        getDriverStatusUseCase.onUnTempSuspendNotificationListener(context)
                    }
                }
            }
        }
    }
}