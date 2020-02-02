package com.mnasat.nashmi.courier.ui.compensation.model

class CompensationItem(
        var id: String = "",
        var orderNumber: String = "",
        var date: String = "",
        var status: CompensationStatus = CompensationStatus.PENDING,
        var type: CompensationType = CompensationType.ORDER_AMOUNT
)