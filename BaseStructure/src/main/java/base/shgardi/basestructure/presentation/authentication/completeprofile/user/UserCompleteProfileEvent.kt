package base.shgardi.basestructure.presentation.authentication.completeprofile.user

import base.shgardi.basestructure.presentation.BaseEvent

sealed class UserCompleteProfileEvent : BaseEvent() {
    object InvalidName: UserCompleteProfileEvent()
    object InvalidEmail: UserCompleteProfileEvent()
}