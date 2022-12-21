package base.shgardi.basestructure.presentation.authentication.changepassword.changepassword

import base.shgardi.basestructure.presentation.BaseEvent

sealed class ChangePasswordEvent : BaseEvent() {
    object InvalidNewPass : ChangePasswordEvent()
    object InvalidCurrentPassword : ChangePasswordEvent()

    data class GoToVerifyPhoneNumberScreen(val mobileNumber: String, val isSMSSent: Boolean) :
        ChangePasswordEvent()
}
