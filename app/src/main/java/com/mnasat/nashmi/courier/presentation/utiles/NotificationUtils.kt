package com.mnasat.nashmi.courier.presentation.utiles

import android.app.Activity
import android.app.NotificationManager
import android.content.Context
import androidx.core.content.ContextCompat.startActivity
import androidx.core.view.accessibility.AccessibilityEventCompat.setAction
import android.content.Intent
import android.os.Build
import android.provider.Settings


object  NotificationUtils {

    fun openSetting(activity: Activity) {
        val intent = Intent()
        intent.action = "android.settings.APP_NOTIFICATION_SETTINGS"

        //for Android 5-7
        intent.putExtra("app_package", activity.packageName)
        intent.putExtra("app_uid", activity.applicationInfo.uid)

        // for Android 8 and above
        intent.putExtra("android.provider.extra.APP_PACKAGE", activity.packageName)

        activity.startActivity(intent)
    }

    fun shouldOpenNotificationSettings(activity: Activity): Boolean{
        val notificationManager: NotificationManager = activity.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M
                && !notificationManager.isNotificationPolicyAccessGranted())
            return true

        return false
    }
    fun openNotificationsSettings(activity: Activity) {
        val intent = Intent(
                Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)
        activity.startActivity(intent)

    }
}