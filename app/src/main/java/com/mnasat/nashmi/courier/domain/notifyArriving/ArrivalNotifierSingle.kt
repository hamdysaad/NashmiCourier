package com.mnasat.nashmi.courier.domain.notifyArriving

import android.util.Log
import app.shgardi.generalconfig.GeneralConfig
import app.shgardi.generalconfig.GeneralConfigSingle
import com.mnasat.nashmi.courier.data.location.LastLocationPref
import com.mnasat.nashmi.courier.domain.models.responses.RunningOrdersResponse
import com.mnasat.nashmi.courier.domain.notifyArriving.arrival.BaseArrival
import com.mnasat.nashmi.courier.domain.usecases.orders.RunningOrders
import com.mnasat.nashmi.courier.presentation.utiles.UpdateDriverLocationSingle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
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
    fun init() {
        addObservers()
    }

    private fun checkIsAnyOrderArrived(runningOrders: List<RunningOrdersResponse>?) {
        runningOrders?.forEach { order ->
            val arrivingType = BaseArrival.isOrderArrived(order)
            notifyArrivingOrder(arrivingType, order.id)
        }
    }

    private fun addObservers() {
        CoroutineScope(Dispatchers.Default).launch {
            runningOrders.currentOrdersState.collectLatest {
                checkIsAnyOrderArrived(it.data)
            }

            updateDriverLocationSingle.lastLocationLD.observeForever {
                checkIsAnyOrderArrived(runningOrders.currentOrdersState.value.data)
            }
        }
    }

    private fun notifyArrivingOrder(type: ArrivingType, orderId: String?) {
        Log.e("notifyArrivingOrder", "notifyArrivingOrder")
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