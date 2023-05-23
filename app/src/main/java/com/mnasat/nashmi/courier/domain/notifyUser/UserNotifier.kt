package com.mnasat.nashmi.courier.domain.notifyUser

import com.mnasat.nashmi.courier.domain.usecases.orders.RunningOrders
import com.mnasat.nashmi.courier.presentation.utiles.UpdateDriverLocationSingle
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserNotifier @Inject constructor(
    private val runningOrders: RunningOrders,
    private val updateDriverLocationSingle: UpdateDriverLocationSingle,
    ) {

    fun notifyWithRange() {

    }

    fun notifyPackageOrder() {

    }

    fun notify45MinutesOrder() {

    }
}