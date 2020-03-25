package com.mnasat.nashmi.courier.utilis

import android.app.Activity
import androidx.core.content.ContextCompat.startActivity
import androidx.core.view.accessibility.AccessibilityEventCompat.setAction
import android.content.Intent


object NotificationUtils {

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
}