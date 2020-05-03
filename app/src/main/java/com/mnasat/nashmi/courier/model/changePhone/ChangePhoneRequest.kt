package com.mnasat.nashmi.courier.model.changePhone

data class ChangePhoneRequest(
        var fcmToken: String,
        var newPhoneNumber: String,
        var userType: Int
)