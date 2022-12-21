package base.shgardi.basestructure.presentation.authentication.emailverification.verifycode

import base.shgardi.basestructure.presentation.BaseEvent

sealed class VerifyCodeEmailEvent: BaseEvent(){
    object ShakeCodeEditText : VerifyCodeEmailEvent()
}
