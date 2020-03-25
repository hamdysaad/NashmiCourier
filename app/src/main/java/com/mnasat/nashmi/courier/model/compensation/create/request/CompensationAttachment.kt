package com.mnasat.nashmi.courier.model.compensation.create.request

data class CompensationAttachment(
    val compensationAttachmentType: Int,
    val imageBase64: String
)