package com.mnasat.nashmi.courier.utilis

import com.crashlytics.android.Crashlytics
import io.fabric.sdk.android.Fabric

object CrashlyticsUtils {


    fun setCurrentActivityKey(name: String) {
        if (!Fabric.isInitialized()) return
        Crashlytics.setString("ACTIVITY", name)
    }


    fun setCurrentFragmentKey(name: String) {
        if (!Fabric.isInitialized()) return
        Crashlytics.setString("FRAGMENT", name)
    }


    fun setCurrentViewModelKey(name: String) {
        if (!Fabric.isInitialized()) return
        Crashlytics.setString("VIEW_MODEL", name)
    }

    fun setURLKey(url: String) {
        if (!Fabric.isInitialized()) return
        Crashlytics.setString("URL", url)
    }

    fun addLogMessage(message: String) {
        if (!Fabric.isInitialized()) return
        Crashlytics.log(message)
    }


    fun trackException(throwable: Throwable, cause: String, message: String? = null) {
        if (!Fabric.isInitialized()) return

        Crashlytics.setString("cause", cause)
        if (message != null)
            Crashlytics.setString("message", message)

        Crashlytics.logException(throwable)
    }


    fun trackException(source: String, cause: String? = null, message: String? = null) {
        if (!Fabric.isInitialized()) return

        if (cause != null)
            Crashlytics.setString("cause", cause)
        if (message != null)
            Crashlytics.setString("message", message)

        Crashlytics.logException(Exception(source))
    }
}