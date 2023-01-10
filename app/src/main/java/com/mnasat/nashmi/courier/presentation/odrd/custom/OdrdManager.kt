package com.mnasat.nashmi.courier.presentation.odrd.custom

import android.app.Application
import com.google.android.libraries.mapsplatform.transportation.driver.api.base.data.DriverContext
import com.google.android.libraries.mapsplatform.transportation.driver.api.ridesharing.RidesharingDriverApi
import com.google.android.libraries.mapsplatform.transportation.driver.api.ridesharing.vehiclereporter.RidesharingVehicleReporter
import com.google.android.libraries.navigation.NavigationApi
import com.google.android.libraries.navigation.Navigator
import com.google.android.libraries.navigation.RoadSnappedLocationProvider
import com.mnasat.nashmi.courier.presentation.home.main.MainActivity
import com.mnasat.nashmi.courier.presentation.odrd.provider.ProviderUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OdrdManager @Inject constructor(
    private val viewModel: OdrdViewModel,
    private val tokenFactory: TokenFactory,
    private val odrdPref: OdrdPref
) {
    private lateinit var activity: MainActivity
    var mNavigator: Navigator? = null
    private lateinit var vehicleReporter: RidesharingVehicleReporter

    fun with(activity: MainActivity): OdrdManager {
        this.activity = activity
        return this
    }

    private val roadSnapped: RoadSnappedLocationProvider
        get() = NavigationApi.getRoadSnappedLocationProvider(application)

    private val application: Application
        get() = activity.applicationContext as Application

    private val vehicleId: String
        get() = odrdPref.getVehicleId()


    fun init() {
        getVehicle()
    }

    private fun initVehicleReporter() {
        if (RidesharingDriverApi.getInstance() != null)
            return

        vehicleReporter =
            RidesharingDriverApi.createInstance(
                DriverContext.builder(application)
                    .setNavigator(mNavigator ?: return)
                    .setProviderId(ProviderUtils.getProviderId(application))
                    .setVehicleId(vehicleId)
                    .setAuthTokenFactory(tokenFactory)
                    .setRoadSnappedLocationProvider(roadSnapped)
                    .setStatusListener { _, status, msg ->
                        OdrdLog.fleetUpdate(status, msg)
                    }.build()
            ).ridesharingVehicleReporter
    }

    private fun getVehicle() {
        CoroutineScope(Dispatchers.IO).launch {
            viewModel.getVehicle(vehicleId) {
                initializeSDK()
            }
        }
    }

    private fun initializeSDK() {
        if (!NavigationApi.areTermsAccepted(application)) {
            NavigationApi.showTermsAndConditionsDialog(activity, "") {
                initializeSDK()
            }
            return
        }

        NavigationApi.getNavigator(application, object : NavigationApi.NavigatorListener {
            override fun onNavigatorReady(navigator: Navigator) {
                mNavigator = navigator
                initVehicleReporter()
                setVehicleOnline()
            }

            override fun onError(@NavigationApi.ErrorCode errorCode: Int) {
                OdrdLog.initializeSDK(errorCode)
            }
        })
    }

    private fun setVehicleOnline() {
        vehicleReporter.setLocationReportingInterval(
            OdrdConfig.DEFAULT_LOCATION_UPDATE_INTERVAL_SECONDS,
            TimeUnit.SECONDS
        )

        vehicleReporter.enableLocationTracking()
    }

    private fun setVehicleOffline() {
        vehicleReporter.disableLocationTracking()
        vehicleReporter.setVehicleState(RidesharingVehicleReporter.VehicleState.OFFLINE)
    }


}