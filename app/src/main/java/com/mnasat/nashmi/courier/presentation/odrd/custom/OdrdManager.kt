package com.mnasat.nashmi.courier.presentation.odrd.custom

import android.app.Application
import base.shgardi.basestructure.base.authentication.ProfilePref
import com.google.android.libraries.mapsplatform.transportation.driver.api.base.data.DriverContext
import com.google.android.libraries.mapsplatform.transportation.driver.api.ridesharing.RidesharingDriverApi
import com.google.android.libraries.mapsplatform.transportation.driver.api.ridesharing.vehiclereporter.RidesharingVehicleReporter
import com.google.android.libraries.navigation.NavigationApi
import com.google.android.libraries.navigation.Navigator
import com.google.common.util.concurrent.FutureCallback
import com.google.common.util.concurrent.Futures
import com.mnasat.nashmi.courier.presentation.home.main.MainActivity
import com.mnasat.nashmi.courier.presentation.odrd.provider.ProviderUtils
import com.mnasat.nashmi.courier.presentation.odrd.utils.TripAuthTokenFactory
import com.mnasat.nashmi.courier.presentation.odrd.utils.VehicleController
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.RunningShiftSingle
import com.mnasat.nashmi.courier.presentation.premiumProgram.vm.PremiumProgramVM
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.*
import java.util.concurrent.Executors
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OdrdManager @Inject constructor(
    private val viewModel: OdrdViewModel,
    private val profilePref: ProfilePref
) {
    private lateinit var vehicleController: VehicleController
    private val executor = Executors.newCachedThreadPool()
    private lateinit var activity: MainActivity
    var mNavigator: Navigator? = null
    private lateinit var vehicleReporter: RidesharingVehicleReporter

    private var authTokenFactory: TripAuthTokenFactory? = null

    fun with(activity: MainActivity): OdrdManager {
        this.activity = activity
        return this
    }

    fun application() = activity.applicationContext as Application

    private fun initVehicleAndPollTrip() {
        val future = vehicleController.initVehicleAndReporter(application())
        Futures.addCallback(
            future, object : FutureCallback<Boolean?> {
                override fun onSuccess(result: Boolean?) {}

                override fun onFailure(e: Throwable) {

                }
            }, executor
        )
    }

    fun initVehicleReporter() {
        vehicleReporter =
            RidesharingDriverApi.createInstance(
                DriverContext.builder(application())
                    .setNavigator(mNavigator ?: return)
                    .setProviderId(ProviderUtils.getProviderId(application()))
                    .setVehicleId(getVehicleId() ?: return)
                    .setAuthTokenFactory(authTokenFactory ?: return)
                    .setRoadSnappedLocationProvider(
                        NavigationApi.getRoadSnappedLocationProvider(
                            application()
                        )
                    )
                    .setStatusListener { statusLevel: DriverContext.StatusListener.StatusLevel,
                                         statusCode: DriverContext.StatusListener.StatusCode,
                                         statusMsg: String ->
                        VehicleController.logLocationUpdate(statusLevel, statusCode, statusMsg)
                    }.build()
            ).ridesharingVehicleReporter
    }

    private fun getVehicleId() = profilePref.getUserInfo().id


    private fun getVehicle() {
        CoroutineScope(Dispatchers.IO).launch {
            val courierId = getVehicleId() ?: return@launch
            viewModel.getVehicle(courierId) {}
        }
    }

    fun initializeSDKs() {

        getVehicle()

        initNavigator()


    }

    private fun initAuthTokenFactory() {
        authTokenFactory =
            TripAuthTokenFactory(
                application(),
                executor,
                getRoadSnappedLocationProvider() ?: return
            )
    }

    private fun initNavigator() {
        NavigationApi.getNavigator(application(), object : NavigationApi.NavigatorListener {
            override fun onNavigatorReady(navigator: Navigator) {
                mNavigator = navigator
                initVehicleController()
                initAuthTokenFactory()
                initVehicleReporter()
                //initVehicleAndPollTrip()
            }

            override fun onError(@NavigationApi.ErrorCode errorCode: Int) {
                OdrdLog.e(errorCode.toString())
            }
        })
    }

    private fun initVehicleController() {
        vehicleController = VehicleController(
            application(),
            mNavigator ?: return,
            getRoadSnappedLocationProvider() ?: return,
            executor,
            application()
        )
    }


    private fun getRoadSnappedLocationProvider() =
        NavigationApi.getRoadSnappedLocationProvider(application())


}