package base.shgardi.basestructure.data.identity.models.requests

import base.shgardi.basestructure.app_base.DEVICE_TYPE

data class LoginRequest(
    var phoneNumber: String,
    val userType: Int,
    val deviceType: String = DEVICE_TYPE,
    val fcmToken: String,
    val userVerificationId: String,
)