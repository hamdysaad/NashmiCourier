package com.mnasat.nashmi.courier.presentation.base

import android.app.Activity
import android.app.Application
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.lifecycle.MutableLiveData
import com.mnasat.nashmi.courier.clean.domain.useCases.base.NashmiApplication
import timber.log.Timber
import java.util.concurrent.atomic.AtomicBoolean
import javax.inject.Inject

abstract class LifecycleApp : AppBase(), Application.ActivityLifecycleCallbacks {

    @Inject
    lateinit var eventLiveDataSingle: EventLiveDataSingle
    var mCurrentActivity: Activity? = null
    var currentActivityv2: Activity? = null
    var isApplicationActive: Boolean? = null
    val inForegroundLD = MutableLiveData<Boolean>()

    private val applicationBackgrounded: AtomicBoolean = AtomicBoolean(true)
    
    private fun onEnterForeground() {
        Timber.e("onEnterForeground")
        eventLiveDataSingle.registerObservers()
        inForegroundLD.postValue(true)
        NashmiApplication.isAppInForeground = true
    }

    private fun onEnterBackground() {
        Timber.e("onEnterBackground")
        inForegroundLD.postValue(false)
        eventLiveDataSingle.unRegisterObservers()
        NashmiApplication.isAppInForeground = false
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
        currentActivityv2 = activity
        determineForegroundStatus()
    }

    override fun onActivityPaused(activity: Activity) {
        try {
            mCurrentActivity = null
            determineBackgroundStatus()
        } catch (ex: Exception) {
            ex.printStackTrace()
        }

    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
        isApplicationActive = true
        currentActivityv2 = activity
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

