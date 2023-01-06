package base.shgardi.basestructure.presentation.authentication.verifyaccount

import androidx.annotation.StringRes
import base.shgardi.basestructure.presentation.BaseEvent

sealed class VerifyAccountEvents : BaseEvent(){

    sealed class Error : VerifyAccountEvents() {
        data class InvalidPhoneNumber(@StringRes val errorMsg: Int): Error()
    }

}
