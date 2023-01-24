package com.mnasat.nashmi.courier.presentation.odrd.custom

import com.mnasat.nashmi.courier.presentation.models.OrderStatus.DELIVERING
import com.mnasat.nashmi.courier.presentation.models.OrderStatus.DRIVER_ASSIGNED
import com.mnasat.nashmi.courier.presentation.models.OrderStatus.PICKING_UP

enum class OdrdDestination {
    UNDEFINED,
    TO_STORE,
    TO_USER,
}

internal fun Int.toDestination(): OdrdDestination {
    return when (this) {
        in listOf(DRIVER_ASSIGNED, PICKING_UP) -> OdrdDestination.TO_STORE
        in listOf(DELIVERING) -> OdrdDestination.TO_USER
        else -> OdrdDestination.UNDEFINED
    }
}