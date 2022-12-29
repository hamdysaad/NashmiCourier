package base.shgardi.basestructure.data.identity.models.requests

import base.shgardi.basestructure.data.identity.UserType
import base.shgardi.basestructure.presentation.authentication.verifyphonenumber.SmsType

data class RetrySmsCodeRequest(
    var phoneNUmber:String? = "",
    var userType:Int? = UserType.USER.typeId,
    var smsType:Int? = SmsType.ValidatePhoneNumber.type
)
