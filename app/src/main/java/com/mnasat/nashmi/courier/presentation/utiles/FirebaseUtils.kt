package com.mnasat.nashmi.courier.presentation.utiles

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.dynamiclinks.FirebaseDynamicLinks
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.mnasat.nashmi.courier.R


fun getUserPhoneNumber(): String {
    return FirebaseAuth.getInstance().currentUser!!.getPhoneNumber()!!
}

fun getFirebaseToken(callback: (String?) -> Unit) {
    FirebaseAuth.getInstance().currentUser?.getIdToken(true)?.addOnCompleteListener { task ->

        if (task.isSuccessful)
            callback.invoke(task.result.token)
        else
            callback.invoke(null)
    }
}

var cacheExpiration: Long? =null
fun initFireBaseRemoteConfig() : FirebaseRemoteConfig {
    val remoteConfig : FirebaseRemoteConfig = FirebaseRemoteConfig.getInstance()
    remoteConfig.setDefaultsAsync(R.xml.remote_config_defaults)
//    val isUsingDeveloperMode = remoteConfig.info.configSettings
//    cacheExpiration = if (isUsingDeveloperMode) {
//        0
//    } else {
//        1800 // 30min in seconds.
//    }
    return remoteConfig
}


fun logEvent(fireBaseAnalytics: FirebaseAnalytics,context: Context, eventName: String, bundle: Bundle) {
    fireBaseAnalytics.logEvent(eventName, bundle)
}

fun logEvent(context: Context, eventName: String, bundle: Bundle) {
    val firebaseAnalytics = FirebaseAnalytics.getInstance(context)
    firebaseAnalytics.logEvent(eventName, bundle)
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
                    deepLink = pendingDynamicLinkData!!.link
                    activity.startActivity(Intent(activity, cls))
                }
            }
            .addOnFailureListener(activity) { e -> Log.w(TAG, "getDynamicLink:onFailure", e) }
 }