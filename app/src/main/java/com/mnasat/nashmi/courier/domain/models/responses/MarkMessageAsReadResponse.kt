package com.mnasat.nashmi.courier.domain.models.responses

data class MarkMessageAsReadResponse(
    val message: String,
    val response: Any,
    val status: String
)