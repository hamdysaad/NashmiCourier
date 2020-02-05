package com.mnasat.nashmi.courier.model.compensation.create.request

import com.mnasat.nashmi.courier.model.compensation.create.request.CompensationAttachment
import com.mnasat.nashmi.courier.model.compensation.create.request.CompensationItem

data class CreateCompensationRequest(
        var compensationAttachment: MutableList<CompensationAttachment> = mutableListOf(),
        var compensationItems: MutableList<CompensationItem> = mutableListOf(),
        var compensationNotes: String = "",
        var compensationType: Int = 0,
        var orderId: String = "",
        var orderNumber: String = ""
)