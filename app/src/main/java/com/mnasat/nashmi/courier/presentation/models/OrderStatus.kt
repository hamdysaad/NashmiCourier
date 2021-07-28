package com.mnasat.nashmi.courier.presentation.models

object OrderStatus {
    const val SUBMITTED = 1
    const val ASSIGNING_DRIVER = 2
    const val DRIVER_ASSIGNED = 3
    const val PICKING_UP = 4
    const val DELIVERING = 5
    const val DELIVERED = 6
    const val CANCELED = 7
    const val NO_DRIVER_FOUND = 8
    const val CANCELED_BY_SYSTEM = 9
}