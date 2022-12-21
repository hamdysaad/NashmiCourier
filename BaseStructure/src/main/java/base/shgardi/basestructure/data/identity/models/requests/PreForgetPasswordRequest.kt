package base.shgardi.basestructure.data.identity.models.requests

import base.shgardi.basestructure.data.identity.UserType

class PreForgetPasswordRequest(
    var phoneNumber: String? = "",
    var userType: Int? = UserType.USER.typeId
)
