package base.shgardi.basestructure.presentation.authentication.emailverification.verifyemail

import base.shgardi.basestructure.presentation.BaseEvent

sealed class VerifyEmailEvent: BaseEvent(){
    object CloseVerificationActivity: VerifyEmailEvent()
}
