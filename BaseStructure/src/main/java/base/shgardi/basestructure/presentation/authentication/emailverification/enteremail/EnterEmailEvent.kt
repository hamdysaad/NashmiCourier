package base.shgardi.basestructure.presentation.authentication.emailverification.enteremail

import base.shgardi.basestructure.presentation.BaseEvent

sealed class EnterEmailEvent : BaseEvent(){
    object GoToVerificationCode : EnterEmailEvent()
}
