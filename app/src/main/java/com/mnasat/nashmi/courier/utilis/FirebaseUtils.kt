package com.mnasat.nashmi.courier.utilis

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.Intent.getIntent
import android.net.Uri
import android.os.Bundle
import android.support.v4.content.ContextCompat.startActivity
import android.util.Log
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.dynamiclinks.FirebaseDynamicLinks
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.activity.completeprofile.CompleteProfileActivity


fun getUserPhoneNumber(): String {
    return FirebaseAuth.getInstance().currentUser!!.getPhoneNumber()!!
}


var cacheExpiration: Long? =null
fun initFireBaseRemoteConfig() : FirebaseRemoteConfig {
    val remoteConfig : FirebaseRemoteConfig = FirebaseRemoteConfig.getInstance()
    remoteConfig.setDefaults(R.xml.remote_config_defaults)
    val isUsingDeveloperMode = remoteConfig.info.configSettings.isDeveloperModeEnabled
    cacheExpiration = if (isUsingDeveloperMode) {
        0
    } else {
        1800 // 30min in seconds.
    }
    return remoteConfig
}


fun logEvent(fireBaseAnalytics: FirebaseAnalytics,context: Context, eventName: String, bundle: Bundle) {
    fireBaseAnalytics.logEvent(eventName, bundle)
}

fun logView(fireBaseAnalytics: FirebaseAnalytics ,activity: Activity) {
    fireBaseAnalytics.setCurrentScreen(activity, activity.javaClass.simpleName, null /* class override */)
}

 fun getDeepLink(activity: Activity,cls : Class<*>,TAG : String) {
    FirebaseDynamicLinks.getInstance()
            .getDynamicLink(activity.intent)
            .addOnSuccessListener(activity) { pendingDynamicLinkData ->
                // Get deep link from result (may be null if no link is found)
                var deepLink: Uri? = null
                if (pendingDynamicLinkData != null) {
                    deepLink = pendingDynamicLinkData!!.getLink()
                    if (deepLink!!.path != null && deepLink!!.path!!.length > 0) {
                        activity.startActivity(Intent(activity, cls))
                    }
                }


            }
            .addOnFailureListener(activity) { e -> Log.w(TAG, "getDynamicLink:onFailure", e) }
 }