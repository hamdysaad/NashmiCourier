//package com.mnasat.nashmi.courier.presentation.odrd.custom
//
//import android.app.Application
//import com.google.android.libraries.mapsplatform.transportation.driver.api.base.data.DriverContext
//import com.google.android.libraries.mapsplatform.transportation.driver.api.ridesharing.RidesharingDriverApi
//import com.google.android.libraries.mapsplatform.transportation.driver.api.ridesharing.vehiclereporter.RidesharingVehicleReporter
//import com.google.android.libraries.navigation.NavigationApi
//import com.google.android.libraries.navigation.Navigator
//import com.google.android.libraries.navigation.RoadSnappedLocationProvider
//import com.mnasat.nashmi.courier.domain.usecases.courierprofile.GetDriverStatusUseCase
//import com.mnasat.nashmi.courier.presentation.odrd.provider.ProviderUtils
//import kotlinx.coroutines.CoroutineScope
//import kotlinx.coroutines.Dispatchers
//import kotlinx.coroutines.flow.collectLatest
//import kotlinx.coroutines.launch
//import java.util.concurrent.TimeUnit
//import javax.inject.Inject
//import javax.inject.Singleton
//
//@Singleton
//class VehicleReporter @Inject constructor(
//    private val tokenFactory: TokenFactory,
//    private val statusUseCase: GetDriverStatusUseCase,
//    private val odrdPref: OdrdPref
//) {
//    private lateinit var application: Application
//    private var vehicleReporter: RidesharingVehicleReporter? = null
//    private var mNavigator: Navigator? = null
//    var isOnline: Boolean = false
//
//    private val roadSnapped: RoadSnappedLocationProvider
//        get() = NavigationApi.getRoadSnappedLocationProvider(application)
//
//    private val vehicleId: String
//        get() = odrdPref.getVehicleId()
//
//
//    fun init(application: Application, mNavigator: Navigator?) {
//        this.application = application
//        this.mNavigator = mNavigator
//        initVehicleReporter()
//        addObservers()
//    }
//
//
//    private fun addObservers() {
//        CoroutineScope(Dispatchers.IO).launch {
//            statusUseCase.driverStatusState.collectLatest {
//                val isOnline = it.data?.canFetchOrdered() ?: return@collectLatest
//                setVehicleStatus(isOnline)
//            }
//        }
//    }
//
//    private fun initVehicleReporter() {
//        if (RidesharingDriverApi.getInstance() != null)
//            return
//
//        vehicleReporter =
//            RidesharingDriverApi.createInstance(
//                DriverContext.builder(application)
//                    .setNavigator(mNavigator ?: return)
//                    .setProviderId(ProviderUtils.getProviderId(application))
//                    .setVehicleId(vehicleId)
//                    .setAuthTokenFactory(tokenFactory)
//                    .setRoadSnappedLocationProvider(roadSnapped)
//                    .setStatusListener { _, status, msg ->
//                        OdrdLog.fleetUpdate(status, msg)
//                    }.build()
//            ).ridesharingVehicleReporter
//
//        setVehicleStatus(isOnline)
//    }
//
//    private fun setVehicleOnline() {
//        vehicleReporter?.setLocationReportingInterval(
//            OdrdConfig.DEFAULT_LOCATION_UPDATE_INTERVAL_SECONDS,
//            TimeUnit.SECONDS
//        )
//
//        vehicleReporter?.enableLocationTracking()
//        vehicleReporter?.setVehicleState(RidesharingVehicleReporter.VehicleState.ONLINE)
//        OdrdLog.d("set vehicle to online")
//    }
//
//    private fun setVehicleOffline() {
//        vehicleReporter?.disableLocationTracking()
//        vehicleReporter?.setVehicleState(RidesharingVehicleReporter.VehicleState.OFFLINE)
//        OdrdLog.e("set vehicle to offline")
//    }
//
//    fun setVehicleStatus(mIsOnline: Boolean) {
//        isOnline = mIsOnline
//        if (isOnline)
//            setVehicleOnline()
//        else
//            setVehicleOffline()
//    }
//
//    fun clear() {
//        vehicleReporter = null
//    }
//}