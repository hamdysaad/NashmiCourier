package com.mnasat.nashmi.courier.ui.activity.base

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.ActivityInfo
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.support.v7.app.AppCompatActivity
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.activity.completeprofile.CompleteProfileActivity
import com.mnasat.nashmi.courier.ui.activity.splash.SplashActivity
import com.mnasat.nashmi.courier.utilis.CHANNEL_ID
import com.mnasat.nashmi.courier.utilis.LocaleUtils
import com.mnasat.nashmi.courier.utilis.getDeepLink

open class BaseActivity : AppCompatActivity() {
    private val TAG = BaseActivity::class.java.simpleName
    private val DEEP_LINK_DELAY = 3500
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        /*Handler().postDelayed({
                    getDeepLink(this, CompleteProfileActivity::class.java, TAG)
                }, DEEP_LINK_DELAY.toLong())*/

        //  Fixed Portrait orientation
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
    }


    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(LocaleUtils.onAttach(base))
    }


}
