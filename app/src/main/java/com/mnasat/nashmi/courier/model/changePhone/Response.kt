package com.mnasat.nashmi.courier.model.changePhone

data class Response(
    val access_token: String,
    val hasPassword: Boolean,
    val isActivated: Boolean,
    val isComplete: Boolean,
    val isSuspended: Boolean,
    val refreshToken: String
)