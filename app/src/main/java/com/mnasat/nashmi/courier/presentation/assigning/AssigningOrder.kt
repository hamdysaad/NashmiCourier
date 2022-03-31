package com.mnasat.nashmi.courier.presentation.assigning

class AssigningOrder {
    var orderId: String? = null
    var counter: AssigningCounter? = null
    var status: AssigningOrderStatus = AssigningOrderStatus.NOT_DISPLAYED
}