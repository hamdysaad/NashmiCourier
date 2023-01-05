package com.mnasat.nashmi.courier.presentation.odrd.custom

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import com.google.android.libraries.navigation.NavigationApi
import com.google.android.libraries.navigation.Navigator
import com.google.common.util.concurrent.FutureCallback
import com.google.common.util.concurrent.Futures
import com.mnasat.nashmi.courier.presentation.odrd.utils.VehicleController
import com.mnasat.nashmi.courier.presentation.odrd.utils.VehicleIdStore
import java.util.*
import java.util.concurrent.Executors

class OdrdManager {
    private lateinit var vehicleController: VehicleController
    private val executor = Executors.newCachedThreadPool()
    private lateinit var mContext: Context

    fun with(context: Context): OdrdManager {
        this.mContext = context
        return this
    }

    fun application() = mContext.applicationContext as Application

    private fun initVehicleAndPollTrip() {
        val future = vehicleController.initVehicleAndReporter(application())
        Futures.addCallback(
            future,
            object : FutureCallback<Boolean?> {
                override fun onSuccess(result: Boolean?) {}

                @SuppressLint("ShowToast")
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


    fun initVehicleController(navigator: Navigator) {
        vehicleController =
            VehicleController(
                application(),
                navigator,
                Objects.requireNonNull(NavigationApi.getRoadSnappedLocationProvider(application())),
                executor,
                mContext
            )
        initVehicleAndPollTrip()
    }
}