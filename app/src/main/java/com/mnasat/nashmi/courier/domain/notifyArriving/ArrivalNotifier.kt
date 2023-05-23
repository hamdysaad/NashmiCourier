package com.mnasat.nashmi.courier.domain.notifyArriving

import com.mnasat.nashmi.courier.domain.usecases.orders.RunningOrders
import com.mnasat.nashmi.courier.presentation.utiles.UpdateDriverLocationSingle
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

    fun notifyWithRange() {

    }

    fun notifyPackageOrder() {

    }

    fun notify45MinutesOrder() {

    }
}