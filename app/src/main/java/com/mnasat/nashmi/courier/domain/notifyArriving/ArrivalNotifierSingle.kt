package com.mnasat.nashmi.courier.domain.notifyArriving

import android.location.Location
import app.shgardi.generalconfig.GeneralConfigSingle
import com.mnasat.nashmi.courier.data.location.LastLocationPref
import com.mnasat.nashmi.courier.domain.models.responses.RunningOrdersResponse
import com.mnasat.nashmi.courier.domain.notifyArriving.arrival.BaseArrival
import com.mnasat.nashmi.courier.domain.usecases.orders.RunningOrders
import com.mnasat.nashmi.courier.presentation.utiles.UpdateDriverLocationSingle
import com.shgardi.basecore.utils.toJsonString
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ArrivalNotifierSingle @Inject constructor(
    private val runningOrders: RunningOrders,
    private val updateDriverLocationSingle: UpdateDriverLocationSingle,
    private val generalConfig: GeneralConfigSingle,
    private val lastLocationPref: LastLocationPref,
    private val notifyArrivingToDropFor45minutesUseCase: NotifyArrivingIn45minutesUseCase,
    private val notifyArrivingToPackagePickupUseCase: NotifyArrivingToPackagePickupUseCase,
    private val notifyArrivingToDropOffUseCase: NotifyArrivingToDropOffUseCase,
) {

    private var lastUpdatedLocation: Location? = null
    private var runningOrdersList: List<RunningOrdersResponse> = emptyList()

    fun init() {
        observeUpdateLocation()
        observeRunningOrders()
    }

    private fun observeRunningOrders() {
        CoroutineScope(Dispatchers.IO).launch {
            runningOrders.currentOrdersState.collectLatest {
                runningOrdersList = it.data ?: emptyList()
                NotifyArrivalLog.e("runningOrdersList ${runningOrdersList.toJsonString()}")
            }
        }
    }

    private fun checkIsAnyOrderArrived(runningOrders: List<RunningOrdersResponse>?) {
        runningOrders?.forEach { order ->
            val arrivingType = BaseArrival.isOrderArrived(order, lastUpdatedLocation)
            notifyArrivingOnSocket(arrivingType, order.id)
            updateIsNotifiedKey(arrivingType, order.id)
        }
    }

    private fun observeUpdateLocation() {
        CoroutineScope(Dispatchers.IO).launch {
            updateDriverLocationSingle.updatedLocationLD.collectLatest {
                lastUpdatedLocation = it
                NotifyArrivalLog.e("lastUpdatedLocation ${lastUpdatedLocation?.latitude},${lastUpdatedLocation?.longitude}")
                checkIsAnyOrderArrived(runningOrders.currentOrdersState.value.data)
            }
        }
    }

    private fun notifyArrivingOnSocket(type: ArrivingType, orderId: String?) {
        NotifyArrivalLog.e("----- ${type.name} -----")
        when (type) {
            ArrivingType.ArrivingIn45minutes -> {
                notifyArrivingToDropFor45minutes(orderId)
            }

            ArrivingType.ArrivingToPackagePickup -> {
                notifyArrivingToPackagePickup(orderId)
            }

            ArrivingType.ArrivingToDropOff -> {
                notifyArrivingToDropOff(orderId)
            }

            ArrivingType.NotArriving -> {

            }
        }
    }

    private fun updateIsNotifiedKey(type: ArrivingType, orderId: String?) {
        runningOrdersList.firstOrNull { it.id == orderId }?.let {
            when (type) {
                ArrivingType.ArrivingIn45minutes -> it.isNotifyArrivingToDropFor45minutes = true
                ArrivingType.ArrivingToPackagePickup -> it.isNotifyArrivingToPackagePickup = true
                ArrivingType.ArrivingToDropOff -> it.isNotifyArrivingToDropOff = true
                ArrivingType.NotArriving -> {}
            }
        }
    }

    private fun refreshRunningOrders() {
        CoroutineScope(Dispatchers.IO).launch {
            delay(2000)
            runningOrders.getRunningOrders()
        }
    }

    private fun notifyArrivingToDropFor45minutes(orderId: String?) {
        val model = NotifyArrivingModel(orderId)
        notifyArrivingToDropFor45minutesUseCase.invoke(model)
    }

    private fun notifyArrivingToPackagePickup(orderId: String?) {
        val model = NotifyArrivingModel(orderId)
        notifyArrivingToPackagePickupUseCase.invoke(model)
    }

    private fun notifyArrivingToDropOff(orderId: String?) {
        val model = NotifyArrivingModel(orderId)
        notifyArrivingToDropOffUseCase.invoke(model)
    }


}