package base.shgardi.basestructure.presentation.authentication.createPassword

import base.shgardi.basestructure.presentation.BaseEvent

sealed class CreateNewPasswordEvent:BaseEvent() {
    object InvalidPass: CreateNewPasswordEvent()
    object InvalidConfirmPass: CreateNewPasswordEvent()
}