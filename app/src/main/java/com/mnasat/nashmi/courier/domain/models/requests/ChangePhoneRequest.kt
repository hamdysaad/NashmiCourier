package com.mnasat.nashmi.courier.domain.models.requests

data class ChangePhoneRequest(
        var fcmToken: String,
        var newPhoneNumber: String,
        var userType: Int
)