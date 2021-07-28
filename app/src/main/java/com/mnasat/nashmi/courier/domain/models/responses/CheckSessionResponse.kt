package com.mnasat.nashmi.courier.domain.models.responses

data class CheckSessionResponse(
    val accessTokenIsValid: Boolean,
    val refreshTokenIsValid: Boolean
)