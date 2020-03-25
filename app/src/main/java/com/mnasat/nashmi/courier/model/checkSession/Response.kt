package com.mnasat.nashmi.courier.model.checkSession

data class Response(
    val accessTokenIsValid: Boolean,
    val refreshTokenIsValid: Boolean
)