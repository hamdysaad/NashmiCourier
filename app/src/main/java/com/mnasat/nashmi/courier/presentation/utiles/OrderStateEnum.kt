package com.mnasat.nashmi.courier.presentation.utiles

enum class OrderStateEnum(val status  : Int) {

    SUBMITTED(1),
    ASSIGNING_DRIVER(2),
    DriverAssigned(3),
    PICKUP(4),
    DELIVERING(5),
    DELIVERED(6),
    Canceled(7),
    NoDriverFound(8),
    CanceledBySystem(9),
}