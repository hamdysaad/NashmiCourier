package base.shgardi.basestructure.presentation.authentication

enum class AuthScreenName {
    //LoginAndRegistration scenario
    VerifyAccount, VerifyPhoneNumber, LoginWithPassword, CreateProfile, CreatePassword, ResetPassword,

    //Change phone number scenario
    ChangePhoneNumber, VerifyNewPhoneNumber,

    //Change phone number scenario
    ChangePassword,VerifyPhoneNumberForChangePassword,SetNewPasswordForChangePassword

}