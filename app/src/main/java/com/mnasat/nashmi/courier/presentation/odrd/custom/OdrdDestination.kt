package com.mnasat.nashmi.courier.presentation.odrd.custom

import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.models.OrderStatus.DELIVERING
import com.mnasat.nashmi.courier.presentation.models.OrderStatus.DRIVER_ASSIGNED
import com.mnasat.nashmi.courier.presentation.models.OrderStatus.PICKING_UP
import com.mnasat.nashmi.courier.presentation.models.OrderType.FOOD
import com.mnasat.nashmi.courier.presentation.models.OrderType.NORMAL
import com.mnasat.nashmi.courier.presentation.models.OrderType.PACKAGE

enum class OdrdDestination {
    NONE,
    TO_STORE,
    TO_USER,
}

internal fun OrderModel.nextDestination(): OdrdDestination {
    if (orderStatus == DELIVERING)
        return OdrdDestination.TO_USER


    if (orderStatus in listOf(DRIVER_ASSIGNED, PICKING_UP) && hasStorePoint())
        return OdrdDestination.TO_STORE

    return OdrdDestination.NONE
}

internal fun OrderModel.hasStorePoint(): Boolean {
    return orderType in listOf(FOOD, NORMAL, PACKAGE)
}