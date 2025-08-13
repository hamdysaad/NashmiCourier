package com.mnasat.nashmi.courier.presentation.updatelocation

import android.location.Location
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import app.shgardi.generalconfig.GeneralConfigSingle
import com.mnasat.nashmi.courier.clean.domain.useCases.base.CourierLocationBaseActivity
import com.mnasat.nashmi.courier.data.location.LastLocationPref
import com.mnasat.nashmi.courier.data.updatelocation.models.SendDriverLocationModel
import com.mnasat.nashmi.courier.domain.models.requests.LocationLatLng
import com.mnasat.nashmi.courier.domain.models.responses.RunningOrdersResponse
import com.mnasat.nashmi.courier.domain.usecases.courierprofile.GetDriverStatusUseCase
import com.mnasat.nashmi.courier.domain.usecases.orders.RunningOrders
import com.mnasat.nashmi.courier.presentation.updatelocation.premiumprogram.ProgramShiftAdapter
import com.mnasat.nashmi.courier.presentation.utiles.toShgardiLatLng
import com.shgardi.basecore.pref.ShgardiAuthenticate
import com.shgardi.network.NetworkResource
import com.shgardi.network.Status
import com.shgardi.polygons.PolygonsLatLng
import com.shgardi.polygons.usecases.CheckLocationOutSidePolygonUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

@Singleton
class UpdateDriverLocationSingle @Inject constructor(
    val auth: ShgardiAuthenticate,
    private val lastLocationPref: LastLocationPref,
    private val runningOrders: RunningOrders,
    private val getDriverStatusUseCase: GetDriverStatusUseCase,
    private val checkLocationOutSidePolygonUseCase: CheckLocationOutSidePolygonUseCase,
    private val generalConfigSingle: GeneralConfigSingle,
    private val programShiftHandler: ProgramShiftAdapter,
    private val updateDriverLocationUseCase: UpdateDriverLocationUseCase
) {


    private var activity: CourierLocationBaseActivity<*>? = null
    private var requestParam = SendDriverLocationModel()
    private var lastLocation: Location? = null
    private var canUpdateLocation = true

    var lastLocationLD = MutableLiveData<NetworkResource<Location?>>()
    var updatedLocationLD = MutableStateFlow<Location?>(null)

    private var refreshLocationJop: Job? = null
    private var updateLocationJob: Job? = null
    private var invokeUpdateLocationScope = CoroutineScope(Dispatchers.IO)
    private val invokeUpdateLocationMutex = Mutex()

    init {
        lastLocationPref.getLastLocation()?.let {
            lastLocationLD.postValue(NetworkResource.success(Location("").apply {
                latitude = it.latitude
                longitude = it.longitude
            }))
        }

        CoroutineScope(Dispatchers.IO).launch {
            runningOrders.currentOrdersState.combine(getDriverStatusUseCase.driverStatusState) { runningOrders, driverStatus ->

                UpdateLocationLogger.log("init currentOrdersState.combine(getDriverStatusUseCase.driverStatusState) runningOrders:$runningOrders, driverStatus:$driverStatus")
                if(driverStatus.status != Status.LOADING){
                    val orderLocationDateList = if (runningOrders.data?.isNotEmpty() == true) runningOrders.data?.map { it.orderLocationData() } else null
                    requestParam.orderLocationData = orderLocationDateList
                }

                if (driverStatus.status != Status.LOADING){
                    val status = driverStatus.data ?: return@combine
                    val isActive = status.isActive
                    val isSuspended = status.isSuspended || status.isTempSuspended
                    setIsDedicated(driverStatus.data?.isDedicatedCourier ?: false)
                    val isOn = status.isOn
                    val enableUpdateLocation = isActive && !isSuspended && isOn
                    enableUpdateLocation(enableUpdateLocation)
                    if(enableUpdateLocation){
                        invokeUpdateLocation(forceInvoke = true)
                    }
                }

                if(runningOrders.status != Status.LOADING && driverStatus.status != Status.LOADING) {
                    invokeUpdateLocation(forceInvoke = true)
                }

            }.collectLatest {}
        }
    }


    private fun initJobs(){
        invokeUpdateLocationScope = CoroutineScope(Dispatchers.IO)
    }


    fun initLocationUpdate(activity: CourierLocationBaseActivity<*>) {
        this.activity = activity
        initJobs()
//        refreshGetCurrentLocation()
        initGetLocation {
            CoroutineScope(Dispatchers.Main).launch {
                observerRunningShift()
                auth.getOnAuthenticatedAbservable().observeForever {
                    val accessToken = it.accessToken ?: ""
                    val isEnable = accessToken.isNotEmpty()
                    if (isEnable) {
                        UpdateLocationLogger.log("Call updateLocation fun from observeAuthentication from initLocationUpdate")
                        updateLocation()
                    } else
                        stopUpdateLocation()
                }
            }
        }
    }

    private fun initGetLocation(function: () -> Unit) {
        activity?.getLocationBuilder()?.addOnLoading {
        }?.addOnSuccess {
            if (it == null) {
                initGetLocation(function)
                return@addOnSuccess
            }
            onLocationSuccess(it)
            UpdateLocationLogger.log("Call updateLocation fun from addOnSuccess from initGetLocation")
            updateLocation()
            function()
        }?.addOnError {
            lastLocationLD.postValue(NetworkResource.error(null))
        }?.addOnPermissionDeny {
            lastLocationLD.postValue(NetworkResource.error(null))
        }?.getCurrentLocation()
    }


//    private fun initOnDriverStateUpdate() {
//        getDriverStatusUseCase.driverStatusState.asLiveData().observeForever {
//            UpdateLocationLogger.log("initOnDriverStateUpdate observeForever:$it")
//            if (it.status == Status.LOADING) return@observeForever
//            val status = it.data ?: return@observeForever
//            val isActive = status.isActive
//            val isSuspended = status.isSuspended || status.isTempSuspended
//            setIsDedicated(it.data?.isDedicatedCourier ?: false)
//            val isOn = status.isOn
//            val enableUpdateLocation = isActive && !isSuspended && isOn
//            enableUpdateLocation(enableUpdateLocation)
//        }
//    }

    private fun stopUpdateLocation() {
        updateLocationJob?.cancel()
    }

    private fun enableUpdateLocation(mCanUpdateLocation: Boolean) {
        canUpdateLocation = mCanUpdateLocation
    }


    private fun updateLocation(count: Int = 1) {
        val activity = activity ?: return
        if (count > 5) {
            return
        }
        activity.getLocationBuilder()?.addOnLoading {
        }?.addOnSuccess {
            if (it == null) {
                updateLocationJob?.cancel()
                refreshLocationJop?.cancel()
                UpdateLocationLogger.log("Call updateLocation fun from addOnSuccess from updateLocation when it == null")
                updateLocation(count + 1)
            }
            onLocationSuccess(it)
            updateLocationJob?.cancel()
            refreshLocationJop?.cancel()
            updateLocationJob = CoroutineScope(Dispatchers.IO).launch {
                delay(DELAY_TIME)
                UpdateLocationLogger.log("Call updateLocation fun from addOnSuccess from updateLocation after delay")
                updateLocation()
            }
        }?.addOnError {
            lastLocationLD.postValue(NetworkResource.error(null))
        }?.addOnPermissionDeny {
            lastLocationLD.postValue(NetworkResource.error(null))
        }?.getCurrentLocation()

        refreshLocationJop?.cancel()
        refreshLocationJop = CoroutineScope(Dispatchers.IO).launch {
            delay(1 * 60 * 1000L)
            UpdateLocationLogger.log("Call updateLocation fun from refreshLocationJop from updateLocation after delay")
            updateLocation()
        }
    }

    private fun onLocationSuccess(it: Location?) {
        lastLocation = it
        lastLocationLD.postValue(NetworkResource.success(it))
        UpdateLocationLogger.log("Call invokeUpdateLocation fun from onLocationSuccess")
        invokeUpdateLocation(it, false)
    }

    private fun observerRunningShift() {
        CoroutineScope(Dispatchers.Default).launch {
            programShiftHandler.programShift.collectLatest {
                requestParam.isInGuaranteeShift = it.hasShift
                requestParam.zoneId = it.zoneId?.toInt()
            }
        }
    }

    fun blockForceAssign() {
        requestParam.hasAssigningOrder = true
        UpdateLocationLogger.log("Call invokeUpdateLocation fun from blockForceAssign")
        invokeUpdateLocation(forceInvoke = true)
        releaseForceAssign(generalConfigSingle.getGeneralConfigModel().getOneToOneTimerAcceptance())
    }

    private fun releaseForceAssign(timer: Int = 0) {
        CoroutineScope(Dispatchers.IO).launch {
            delay(1000 * timer.toLong())
            requestParam.hasAssigningOrder = null
            UpdateLocationLogger.log("Call invokeUpdateLocation fun from releaseForceAssign")
            invokeUpdateLocation(forceInvoke = true)
        }
    }

    private fun invokeUpdateLocation(location: Location? = lastLocation, forceInvoke: Boolean) {
        try {
            initJobs()
            invokeUpdateLocationScope.launch {
                invokeUpdateLocationAsync(location, forceInvoke)
            }
        } catch (ex: Exception) {
            ex.printStackTrace()
        }
    }

    private suspend fun invokeUpdateLocationAsync(location: Location?, forceInvoke: Boolean) {
        try {
            invokeUpdateLocationMutex.withLock {
                location ?: return

                lastLocationPref.saveLastLocation(location.toShgardiLatLng())

                if (!canUpdateLocation) return

                requestParam.location = LocationLatLng(location.latitude, location.longitude)
                with(programShiftHandler.programShiftValue) {
                    if (hasShift)
                        polygon?.let { polygon ->
                            location.toShgardiLatLng().let { currentLocation ->
                                requestParam.isInBoundingGeofencing =
                                    checkLocationOutSidePolygonUseCase.isLocationInArea(
                                        currentLocation.latitude,
                                        currentLocation.longitude,
                                        polygon.getPoints()
                                            .map { PolygonsLatLng(it.latitude, it.longitude) }
                                    )
                                programShiftHandler.updateInZone(requestParam.isInBoundingGeofencing)
                            }
                        }
                }
                updateDriverLocationUseCase.invoke(requestParam, forceInvoke)
                lastLocation = location
                updatedLocationLD.emit(location)
            }
        } catch (e: IllegalArgumentException) {
            e.printStackTrace()
        }
    }

    fun getLastLocation() = lastLocationLD.value?.data?.toShgardiLatLng()

    fun refreshGetCurrentLocation() {
        getDriverStatusUseCase.refresh()
    }

    fun setIsDedicated(isDedicatedCourier: Boolean) {
        if (isDedicatedCourier)
            requestParam.isDedicatedCourier = true
        else
            requestParam.isDedicatedCourier = null
    }

    suspend fun getCurrentLocation() = suspendCoroutine { continuation ->
        val lastLocation = getLastLocation()
        if (lastLocation != null) {
            continuation.resume(lastLocation)
            return@suspendCoroutine
        }
        var observer: Observer<NetworkResource<Location?>>? = null
        observer = Observer {
            if (it.status != Status.LOADING) {
                observer?.let { it1 -> lastLocationLD.removeObserver(it1) }
                continuation.resume(it.data?.toShgardiLatLng())
            }
        }
        CoroutineScope(Dispatchers.Main).launch { lastLocationLD.observeForever(observer) }
    }

    companion object {
        const val DELAY_TIME = 30 * 1000L

    }

    private fun RunningOrdersResponse.orderLocationData(): SendDriverLocationModel.OrderLocationData {
        val orderLocationData = SendDriverLocationModel.OrderLocationData()
        orderLocationData.orderId = this.id
        orderLocationData.buyerId = this.buyerId
        orderLocationData.orderStatus = this.orderStatus
        orderLocationData.orderType = this.orderType
        orderLocationData.dropOffLocation = this.dropOffLocation?.let {
            LocationLatLng(latitude = it.latitude, longitude = it.longitude)
        }
        orderLocationData.pickupLocation = this.pickupLocation?.let {
            LocationLatLng(latitude = it.latitude, longitude = it.longitude)
        }
        return orderLocationData
    }

    fun release(){
        updateLocationJob?.cancel()
        refreshLocationJop?.cancel()
        invokeUpdateLocationScope.cancel()
    }


}

