package com.mnasat.nashmi.courier.domain.models.compensation.create.request

data class CompensationAttachment(
    val compensationAttachmentType: Int,
    val imageBase64: String
)