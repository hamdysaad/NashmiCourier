package com.mnasat.nashmi.courier.presentation.base

import android.app.Activity
import android.app.Application
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import base.shgardi.basestructure.App_base.AppBaseActivity
import org.koin.android.ext.android.inject
import timber.log.Timber
import java.util.concurrent.atomic.AtomicBoolean

open class LifecycleApp : AppBase(), Application.ActivityLifecycleCallbacks {

    val eventLiveDataSingle by inject<EventLiveDataSingle>()
    var mCurrentActivity: Activity? = null

    private val applicationBackgrounded: AtomicBoolean = AtomicBoolean(true)


    fun onEnterForeground() {
        Timber.e("onEnterForeground")
        eventLiveDataSingle.registerObservers()
    }

    fun onEnterBackground() {

        Timber.e("onEnterBackground")

        eventLiveDataSingle.unRegisterObservers()
    }


    override fun onCreate() {
        super.onCreate()
        this.registerActivityLifecycleCallbacks(this)
    }

    private fun determineBackgroundStatus() {
        Handler(Looper.getMainLooper()).postDelayed({
            if (!applicationBackgrounded.get() && mCurrentActivity == null) {
                applicationBackgrounded.set(true)
                onEnterBackground()
            }
        }, INTERVAL_BACKGROUND_STATE_CHANGE)
    }

    private fun determineForegroundStatus() {
        if (applicationBackgrounded.get()) {
            onEnterForeground()
            applicationBackgrounded.set(false)

        }
    }

    override fun onActivityResumed(activity: Activity) {
        mCurrentActivity = activity
        determineForegroundStatus()

        if(activity is AppBaseActivity<*>)
            activity.requestUpdateLocation {
                Timber.e("onUpdateLocation ${it.toString()}")
                eventLiveDataSingle.updateLocation(it)
            }
    }

    override fun onActivityPaused(activity: Activity) {
        mCurrentActivity = null
        determineBackgroundStatus()

        try {
            if(activity is AppBaseActivity<*>)
                activity.stopLocationUpdates()
        }catch (ex : Exception){}

    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {

    }

    override fun onActivityStarted(activity: Activity) {

    }

    override fun onActivityStopped(activity: Activity) {

    }

    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {

    }

    override fun onActivityDestroyed(activity: Activity) {

    }

    companion object {
        const val INTERVAL_BACKGROUND_STATE_CHANGE = 750L
    }


}

