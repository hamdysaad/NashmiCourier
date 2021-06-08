package com.mnasat.nashmi.courier.model.compensation.create.request

data class CreateCompensationRequest(
        var compensationAttachment: MutableList<CompensationAttachment> = mutableListOf(),
        var compensationItems: MutableList<CompensationItem> = mutableListOf(),
        var compensationNotes: String = "",
        var compensationType: Int = 0,
        var orderId: String = "",
        var orderNumber: String = ""
)