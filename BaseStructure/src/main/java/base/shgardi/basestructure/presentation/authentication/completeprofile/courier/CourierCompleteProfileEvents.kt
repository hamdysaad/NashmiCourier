package base.shgardi.basestructure.presentation.authentication.completeprofile.courier

import androidx.annotation.IntRange
import base.shgardi.basestructure.presentation.BaseEvent

sealed class CourierCompleteProfileEvents : BaseEvent() {

    data class SetStep(@IntRange(from = 0, to = 3) val step: Int) : CourierCompleteProfileEvents()
    object ShowWaitingForReviewDialog : CourierCompleteProfileEvents()
    object GoToMain : CourierCompleteProfileEvents()
}