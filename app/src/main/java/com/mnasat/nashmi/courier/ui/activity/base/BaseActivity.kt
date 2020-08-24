package com.mnasat.nashmi.courier.ui.activity.base


import android.content.Context
import android.content.pm.ActivityInfo
import android.os.Bundle
import android.os.Handler
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.ViewDataBinding
import base.shgardi.basestructure.base.BaseActivity
import com.google.android.gms.maps.MapView
import com.google.firebase.perf.FirebasePerformance
import com.mnasat.nashmi.courier.revamp.base_integration.CourierAppBaseActivity
import com.mnasat.nashmi.courier.ui.activity.splash.SplashActivity
import com.mnasat.nashmi.courier.utilis.CrashlyticsUtils
import com.mnasat.nashmi.courier.utilis.LocaleUtils
import com.mnasat.nashmi.courier.utilis.getDeepLink
import rx.Observable
import rx.android.schedulers.AndroidSchedulers
import rx.schedulers.Schedulers


//open class BaseActivity<T : ViewDataBinding> : CourierAppBaseActivity<ViewDataBinding>() {
open class BaseActivity : CourierAppBaseActivity<ViewDataBinding>() {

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

    private fun initializeGoogleMap() {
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

//    override fun attachBaseContext(base: Context) {
//        super.attachBaseContext(LocaleUtils.onAttach(base))
//    }

    override val layoutRes: Int
        get() = 0

    override fun setActivityContentView(activity: AppCompatActivity) {}

    override fun initUI(savedInstanceState: Bundle?) {

    }


}
