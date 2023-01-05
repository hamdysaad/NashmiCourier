package com.mnasat.nashmi.courier.presentation.odrd.custom

import android.app.Application
import com.google.android.libraries.navigation.NavigationApi
import com.google.android.libraries.navigation.Navigator
import com.google.common.util.concurrent.FutureCallback
import com.google.common.util.concurrent.Futures
import com.mnasat.nashmi.courier.presentation.home.main.MainActivity
import com.mnasat.nashmi.courier.presentation.odrd.utils.VehicleController
import java.util.*
import java.util.concurrent.Executors

object OdrdManager {
    private lateinit var vehicleController: VehicleController
    private val executor = Executors.newCachedThreadPool()
    private lateinit var activity: MainActivity
    var mNavigator: Navigator? = null

    fun with(activity: MainActivity): OdrdManager {
        this.activity = activity
        return this
    }

    fun application() = activity.applicationContext as Application

    private fun initVehicleAndPollTrip() {
        val future = vehicleController.initVehicleAndReporter(application())
        Futures.addCallback(
            future,
            object : FutureCallback<Boolean?> {
                override fun onSuccess(result: Boolean?) {}

                override fun onFailure(e: Throwable) {

                }
            },
            executor
        )
    }

    fun initializeSDKs() {
        NavigationApi.getNavigator(
            application(),
            object : NavigationApi.NavigatorListener {
                override fun onNavigatorReady(navigator: Navigator) {
                    val app = application()
                    mNavigator = navigator
                    vehicleController =
                        VehicleController(
                            application(),
                            navigator,
                            Objects.requireNonNull(NavigationApi.getRoadSnappedLocationProvider(app)),
                            executor,
                            application()
                        )
                    initVehicleAndPollTrip()
                }

                override fun onError(@NavigationApi.ErrorCode errorCode: Int) {
                    OdrdLog.e(errorCode.toString())
                }
            }
        )
    }
}