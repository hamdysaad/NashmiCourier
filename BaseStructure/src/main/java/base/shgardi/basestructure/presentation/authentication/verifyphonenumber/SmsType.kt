package base.shgardi.basestructure.presentation.authentication.verifyphonenumber

enum class SmsType(val type: Int?) {
    UserSMSVerificationAuthCode(2),
    ForgetPasswordCode(3),
    ValidatePhoneNumber(4)
}