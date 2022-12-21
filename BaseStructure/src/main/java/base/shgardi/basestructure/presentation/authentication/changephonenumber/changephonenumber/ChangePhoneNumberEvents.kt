package base.shgardi.basestructure.presentation.authentication.changephonenumber.changephonenumber

import base.shgardi.basestructure.presentation.BaseEvent

sealed class ChangePhoneNumberEvents : BaseEvent() {

    object ShakePhoneEditText : ChangePhoneNumberEvents()
    object ShowInvalidPhoneNumberDialog : ChangePhoneNumberEvents()

    data class GoToVerificationScreen(
        val isUsingFirebase: Boolean,
        val validPhoneNumber: String
    ) : ChangePhoneNumberEvents()

}
