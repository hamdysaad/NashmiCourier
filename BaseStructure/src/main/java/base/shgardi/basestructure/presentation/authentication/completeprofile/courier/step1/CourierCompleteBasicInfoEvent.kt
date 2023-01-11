package base.shgardi.basestructure.presentation.authentication.completeprofile.courier.step1

import base.shgardi.basestructure.presentation.BaseEvent

sealed class CourierCompleteBasicInfoEvent : BaseEvent() {

    data class ShowIdNotAvailible(val encryptedPhoneNumber: String) : CourierCompleteBasicInfoEvent()
    data class GoToNextStep(val request: CourierProfileFirstStepRequest): CourierCompleteBasicInfoEvent()

    //Error events
    object InvalidName: CourierCompleteBasicInfoEvent()
    object InvalidEmail: CourierCompleteBasicInfoEvent()
    object InvalidNationalID: CourierCompleteBasicInfoEvent()
}

