package com.mnasat.nashmi.courier.domain.models.responses

data class ChangePhone(
    val access_token: String,
    val hasPassword: Boolean,
    val isActivated: Boolean,
    val isComplete: Boolean,
    val isSuspended: Boolean,
    val refreshToken: String
)