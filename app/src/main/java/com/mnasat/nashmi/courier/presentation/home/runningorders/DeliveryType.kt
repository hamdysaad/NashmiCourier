package com.mnasat.nashmi.courier.presentation.home.runningorders


enum class DeliveryType(val value: Int) {
    None(0),
    ByShgardi(1),
    ByShgardiPremium(2),
    DeliveryByHimself(3),
    Pickup(4),
    DineIn(5),
    ThirdPartyIntegration(6),
    DriveThrough(7),
    ByShgardiManualAssign(8),
}