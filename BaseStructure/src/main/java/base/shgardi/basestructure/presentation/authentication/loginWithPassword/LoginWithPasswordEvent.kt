package base.shgardi.basestructure.presentation.authentication.loginWithPassword

import androidx.annotation.StringRes
import base.shgardi.basestructure.presentation.BaseEvent

sealed class LoginWithPasswordEvent: BaseEvent() {

    data class ShakePasswordView(
        @StringRes val stringId : Int
    ): LoginWithPasswordEvent()

    data class GoToVerifyPhoneNumberScreen(val isSMSSent: Boolean): LoginWithPasswordEvent()

    object  GoToMainScreen: LoginWithPasswordEvent()
}