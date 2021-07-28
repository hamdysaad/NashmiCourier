package com.mnasat.nashmi.courier.domain.models.responses

data class GetCheckSessionResponse(
        val message: String,
        val checkSessionResponse: CheckSessionResponse,
        val status: String
)