package base.shgardi.basestructure.data.identity.models.requests

import base.shgardi.basestructure.app_base.DEVICE_TYPE
import base.shgardi.basestructure.data.identity.UserType

data class LoginWithPasswordRequest(
    var password: String? = "",
    var fcmToken: String? = "",
    var deviceType: String? = DEVICE_TYPE,
    var phoneNumber: String? = "",
    var userType: Int? = UserType.USER.typeId
)