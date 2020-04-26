package com.mnasat.nashmi.courier.ui.activity.base


import android.content.Context
import android.content.pm.ActivityInfo
import android.os.Build
import android.os.Bundle
import android.os.Handler
import androidx.appcompat.app.AppCompatActivity
import android.util.Log
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.activity.completeprofile.CompleteProfileActivity
import com.mnasat.nashmi.courier.ui.activity.login.LoginActivity
import com.mnasat.nashmi.courier.ui.activity.splash.SplashActivity
import com.mnasat.nashmi.courier.utilis.CHANNEL_ID
import com.mnasat.nashmi.courier.utilis.LocaleUtils
import com.mnasat.nashmi.courier.utilis.getDeepLink
import rx.functions.Action1
import com.google.android.gms.maps.MapView
import com.google.firebase.perf.FirebasePerformance
import com.mnasat.nashmi.courier.fcm.FCMManager
import com.mnasat.nashmi.courier.utilis.CrashlyticsUtils
import rx.Observable
import rx.android.schedulers.AndroidSchedulers
import rx.schedulers.Schedulers
import java.util.concurrent.Callable


open class BaseActivity : AppCompatActivity() {
    private val TAG = BaseActivity::class.java.simpleName
    private val DEEP_LINK_DELAY = 3500
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val myTrace = FirebasePerformance.getInstance().newTrace("test_trace")
        CrashlyticsUtils.setCurrentActivityKey(this::class.java.simpleName)
        myTrace.start()

        Handler().postDelayed({
                    getDeepLink(this, SplashActivity::class.java, TAG)
                }, DEEP_LINK_DELAY.toLong())

        initializeGoogleMap()
       // FCMManager.prepareFCMToken(baseContext)

        //  Fixed Portrait orientation
        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
    }

    private fun initializeGoogleMap(){
        Observable.fromCallable {
            val mapView = MapView(this@BaseActivity)
            mapView.onCreate(null)
            null
        }.subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                { Log.i("Google Maps", "Initialised Google Maps.") },
                        { ignorable ->
                            Log.w("Google Maps", "[EXPECTED] Initialized Google Maps but got: " + ignorable.message)
                        })
    }

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(LocaleUtils.onAttach(base))
    }


}
