package com.mnasat.nashmi.courier.domain.notifyArriving

import com.mnasat.nashmi.courier.domain.usecases.orders.RunningOrders
import com.mnasat.nashmi.courier.presentation.utiles.UpdateDriverLocationSingle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ArrivalNotifier @Inject constructor(
    private val runningOrders: RunningOrders,
    private val updateDriverLocationSingle: UpdateDriverLocationSingle,
    private val notifyArrivingToDropFor45minutesUseCase: NotifyArrivingToDropFor45minutesUseCase,
    private val notifyArrivingToPackagePickupUseCase: NotifyArrivingToPackagePickupUseCase,
    private val notifyArrivingToDropOffUseCase: NotifyArrivingToDropOffUseCase,

    ) {
    init {
        addObservers()
    }

    private fun addObservers() {
        CoroutineScope(Dispatchers.Default).launch {
            runningOrders.currentOrdersState.collectLatest {

            }
        }
    }

    fun notifyArrivingToDropFor45minutes() {

    }

    fun notifyArrivingToPackagePickup() {

    }

    fun notifyArrivingToDropOff() {

    }
}