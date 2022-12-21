package base.shgardi.basestructure.presentation.authentication.verifyphonenumber

import base.shgardi.basestructure.presentation.BaseEvent

sealed class VerifyPhoneNumberEvent : BaseEvent() {

    object ShakeCodeEditText : VerifyPhoneNumberEvent()
    object TriggerTimer : VerifyPhoneNumberEvent()

    //We are forced to verify phone number by firebase in the activity because PhoneAuthProvider requires activity
    data class SendCodeByFirebase(
        val phoneNumber: String
    ) : VerifyPhoneNumberEvent()

    data class VerifyPhoneNumber(
        val code: String,
        val verificationId: String
    ) : VerifyPhoneNumberEvent()

}
