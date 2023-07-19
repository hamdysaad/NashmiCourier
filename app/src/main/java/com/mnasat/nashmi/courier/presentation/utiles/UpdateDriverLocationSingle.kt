package com.mnasat.nashmi.courier.presentation.utiles

import android.content.Context
import android.location.Location
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import androidx.lifecycle.asLiveData
import app.shgardi.generalconfig.GeneralConfigSingle
import com.mnasat.nashmi.courier.clean.domain.useCases.base.CourierLocationBaseActivity
import com.mnasat.nashmi.courier.data.location.LastLocationPref
import com.mnasat.nashmi.courier.domain.models.requests.LocationLatLng
import com.mnasat.nashmi.courier.domain.models.requests.SendDriverLocationModel
import com.mnasat.nashmi.courier.domain.models.responses.RunningOrdersResponse
import com.mnasat.nashmi.courier.domain.usecases.courierprofile.GetDriverStatusUseCase
import com.mnasat.nashmi.courier.domain.usecases.orders.RunningOrders
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.OutOfZoneNotification
import com.mnasat.nashmi.courier.presentation.premiumProgram.single.RunningShiftSingle
import com.shgardi.basecore.data.BasePreferenceStorage
import com.shgardi.basecore.pref.ShgardiAuthenticate
import com.shgardi.courier.talqa.domain.TalqaRunningShiftHandler
import com.shgardi.network.NetworkResource
import com.shgardi.network.Status
import com.shgardi.polygons.PolygonsLatLng
import com.shgardi.polygons.usecases.CheckIsInPolygonAreaUseCase
import com.shgardi.polygons.usecases.CheckLocationOutSidePolygonUseCase
import com.shgardi.socket.SocketService
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

@Singleton
class UpdateDriverLocationSingle @Inject constructor(
    private val socketService: SocketService,
    val auth: ShgardiAuthenticate,
    private val lastLocationPref: LastLocationPref,
    private val outOfZoneNotification: OutOfZoneNotification,
    private val runningShiftSingle: RunningShiftSingle,
    private val runningOrders: RunningOrders,
    private val getDriverStatusUseCase: GetDriverStatusUseCase,
    @ApplicationContext context: Context,
    private val checkLocationOutSidePolygonUseCase: CheckLocationOutSidePolygonUseCase,
    private val generalConfigSingle: GeneralConfigSingle,
    private val talqaRunningShiftHandler: TalqaRunningShiftHandler
) : BasePreferenceStorage(context) {

    private var refreshLocationJop: Job? = null
    private var getCurrentLocationResource: NetworkResource<Location?>? = null
    private var getCurrentLocationResourceJob: Job? = null
    private var activity: CourierLocationBaseActivity<*>? = null
    private var updateLocationJob: Job? = null
    private var requestParam = SendDriverLocationModel()
    private var callback: ((Location?) -> Unit)? = null
    private var lastLocation: Location? = null
    private var canUpdateLocation = true

    var lastLocationLD = MutableLiveData<NetworkResource<Location?>>()
    var updatedLocationLD = MutableStateFlow<Location?>(null)
    val invokeUpdateLocationScope = CoroutineScope(Dispatchers.IO)
    private val invokeUpdateLocationMutex = Mutex()

    init {
        lastLocationPref.getLastLocation()?.let {
            lastLocationLD.postValue(NetworkResource.success(Location("").apply {
                latitude = it.latitude
                longitude = it.longitude
            }))
        }
        observeRunningOrders()
    }


    fun initLocationUpdate(activity: CourierLocationBaseActivity<*>) {
        //updateLocationTest()

        Timber.e("requestLocationUpdate")
        this.activity = activity
        initGetLocation {
            initOnDriverStateUpdate()
            CoroutineScope(Dispatchers.Main).launch {
                observerRunningShift()
                auth.getOnAuthenticatedAbservable().observeForever {
                    Timber.e(" auth.getOnAuthenticatedAbservable().observeForever $it")
                    val accessToken = it.accessToken ?: ""
                    val isEnable = accessToken.isNotEmpty()
                    if (isEnable) {
                        Timber.i("UpdateLocation: call updateLocation from initLocationUpdate")
                        updateLocation()
                    } else
                        stopUpdateLocation()
                }
            }
        }
    }

    private fun observeRunningOrders() {
        CoroutineScope(Dispatchers.IO).launch {
            runningOrders.currentOrdersState.collectLatest { it ->
                if (it.status == Status.LOADING) return@collectLatest
                val orderLocationDateList =
                    if (it.data?.isNotEmpty() == true) it.data?.map { it.orderLocationData() } else null
                Timber.i("UpdateLocation orderLocationDataList: $orderLocationDateList")
                requestParam.orderLocationData = orderLocationDateList
            }
        }
    }

    private fun initGetLocation(function: () -> Unit) {
        setCurrentLocationResource(NetworkResource.loading())
        activity?.getLocationBuilder()?.addOnLoading {
            setCurrentLocationResource(NetworkResource.loading())
        }?.addOnSuccess {
            if (it == null) {
                initGetLocation(function)
                return@addOnSuccess
            }
            Timber.i("UpdateLocation: call onLocationSuccess from initGetLocation: ")
            onLocationSuccess(it)
            Timber.i("UpdateLocation: call updateLocation from initGetLocation: ")
            updateLocation()
            function()
        }?.addOnError {
            lastLocationLD.postValue(NetworkResource.error(null))
        }?.addOnPermissionDeny {
            lastLocationLD.postValue(NetworkResource.error(null))
        }?.getCurrentLocation()
    }


    private fun initOnDriverStateUpdate() {
        getDriverStatusUseCase.driverStatusState.asLiveData().observeForever {
            // Timber.e("UpdateLocation getDriverStatusUseCase.driverStatusState $it")
            if (it.status == Status.LOADING) return@observeForever
            val status = it.data ?: return@observeForever
            val isActive = status.isActive
            val isSuspended = status.isSuspended
            val isOn = status.isOn
            val enableUpdateLocation = isActive && !isSuspended && isOn
            enableUpdateLocation(enableUpdateLocation)
        }
    }

    private fun stopUpdateLocation() {
        updateLocationJob?.cancel()
    }

    private fun enableUpdateLocation(mCanUpdateLocation: Boolean) {
        canUpdateLocation = mCanUpdateLocation
        refreshGetCurrentLocation()
    }


    private fun updateLocation(count: Int = 1) {
        val activity = activity ?: return
        if (count > 5) {
            setCurrentLocationResource(NetworkResource.Companion.error(null))
            return
        }
        activity.getLocationBuilder()?.addOnLoading {
            setCurrentLocationResource(NetworkResource.loading())
        }?.addOnSuccess {
            if (it == null) {
                updateLocationJob?.cancel()
                refreshLocationJop?.cancel()
                Timber.i("UpdateLocation: call updateLocation from updateLocation with location == null ")
                updateLocation(count + 1)
            }
            Timber.i("UpdateLocation: call onLocationSuccess from updateLocation: ")
            onLocationSuccess(it)
            updateLocationJob?.cancel()
            refreshLocationJop?.cancel()
            updateLocationJob = CoroutineScope(Dispatchers.IO).launch {
                delay(DELAY_TIME)
                Timber.i("UpdateLocation: call updateLocation from updateLocation  from updateLocationJob")
                updateLocation()
            }
        }?.addOnError {
            lastLocationLD.postValue(NetworkResource.error(null))
            setCurrentLocationResource(lastLocationLD.value)
        }?.addOnPermissionDeny {
            lastLocationLD.postValue(NetworkResource.error(null))
        }?.getCurrentLocation()

        refreshLocationJop?.cancel()
        refreshLocationJop = CoroutineScope(Dispatchers.IO).launch {
            delay(1 * 60 * 1000L)
            Timber.i("UpdateLocation: call updateLocation from updateLocation from refreshLocationJob")
            updateLocation()
        }
    }

    private fun onLocationSuccess(it: Location?) {
        Timber.i("UpdateLocation: onLocationSuccess")
        lastLocation = it
        lastLocationLD.postValue(NetworkResource.success(it))
        invokeUpdateLocation(it, false)
        setCurrentLocationResource(lastLocationLD.value)
    }

    private fun setCurrentLocationResource(resource: NetworkResource<Location?>?) {
        getCurrentLocationResource = resource
        getCurrentLocationResourceJob?.cancel()
        if (resource?.status == Status.LOADING) {
            getCurrentLocationResourceJob = CoroutineScope(Dispatchers.IO).launch {
                delay(30 * 1000L)
                getCurrentLocationResource = NetworkResource.error(null)
            }
        }
    }

    private fun observerRunningShift() {
        runningShiftSingle.runningShiftLD.observeForever {
            val hasRunningShift = if (it != null) true else null
            requestParam.isInGuaranteeShift = hasRunningShift
            requestParam.zoneId = it?.zoneId
        }
    }

    fun blockForceAssign() {
        Timber.i("UpdateLocation blockForceAssign")
        requestParam.hasAssigningOrder = true
        invokeUpdateLocation(forceInvoke = true)
        releaseForceAssign(generalConfigSingle.getGeneralConfigModel().getOneToOneTimerAcceptance())
    }

    private fun releaseForceAssign(timer: Int = 0) {
        Timber.i("UpdateLocation releaseForceAssign")
        CoroutineScope(Dispatchers.IO).launch {
            delay(1000 * timer.toLong())
            requestParam.hasAssigningOrder = null
            invokeUpdateLocation(forceInvoke = true)
        }
    }

    private fun invokeUpdateLocation(location: Location? = lastLocation, forceInvoke: Boolean) {
        if (forceInvoke && invokeUpdateLocationMutex.isLocked) invokeUpdateLocationMutex.unlock(this)
        if (invokeUpdateLocationMutex.isLocked.not()) {
            invokeUpdateLocationScope.launch {
                invokeUpdateLocation(location)
            }
        }
    }

    private suspend fun invokeUpdateLocation(location: Location?) {
        try {
            invokeUpdateLocationMutex.withLock {
                location ?: return

                lastLocationPref.saveLastLocation(location.toShgardiLatLng())

                if (!canUpdateLocation) return

                requestParam.location = LocationLatLng(location.latitude, location.longitude)
                val polygons = runningShiftSingle.polygonLD.value
                Timber.e("polygons $polygons")
                polygons?.let { polygon ->
                    location.toShgardiLatLng().let { currentLocation ->
                        requestParam.isInBoundingGeofencing =
                            checkLocationOutSidePolygonUseCase.isLocationInArea(
                                currentLocation.latitude,
                                currentLocation.longitude,
                                polygon.getPoints().map { PolygonsLatLng(it.latitude, it.longitude) }
                            )
                    }
                }
                outOfZoneNotification.check(requestParam)
                Timber.i("UpdateLocation -> $requestParam")
                socketService.invoke(UPDATE_DRIVER_LOCATION, requestParam)
                callback?.invoke(location)
                lastLocation = location
                updatedLocationLD.emit(location)
                talqaRunningShiftHandler.onNewLocation(location)
            }
        } catch (e: IllegalArgumentException) {
            e.printStackTrace()
        }
    }


    fun getLastLocation() = lastLocationLD.value?.data?.toShgardiLatLng()


    fun refreshGetCurrentLocation() {
        CoroutineScope(Dispatchers.Default).launch {
            val driverStatus = getDriverStatusUseCase.invoke()
            val isOnline = driverStatus.data?.isOn == true
            val isActive = driverStatus.data?.isActive == true
            val isSuspended = driverStatus.data?.isSuspended == true
            if (isOnline && isActive && !isSuspended) {
                Timber.i("UpdateLocation: Call updateLocation from refreshGetCurrentLocation")
                updateLocation()
            }
        }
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
        observer = Observer<NetworkResource<Location?>> {
            if (it.status != Status.LOADING) {
                observer?.let { it1 -> lastLocationLD.removeObserver(it1) }
                continuation.resume(it?.data?.toShgardiLatLng())
            }
        }
        CoroutineScope(Dispatchers.Main).launch { lastLocationLD.observeForever(observer) }

    }

    companion object {
        const val DELAY_TIME = 30 * 1000L

    }

}

private fun RunningOrdersResponse.orderLocationData(): SendDriverLocationModel.OrderLocationData {
    val orderLocationData = SendDriverLocationModel.OrderLocationData()
    orderLocationData.orderId = this.id
    orderLocationData.buyerId = this.buyerId
    return orderLocationData
}
