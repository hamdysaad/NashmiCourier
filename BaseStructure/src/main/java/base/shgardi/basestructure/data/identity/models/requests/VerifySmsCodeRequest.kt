package base.shgardi.basestructure.data.identity.models.requests

import base.shgardi.basestructure.data.identity.UserType
import base.shgardi.basestructure.presentation.authentication.verifyphonenumber.SmsType

data class VerifySmsCodeRequest(
    var phoneNumber:String? = "",
    var userType:Int? = UserType.USER.typeId,
    var code:String? = "",
    var smsType:Int? = SmsType.UserSMSVerificationAuthCode.type
)

