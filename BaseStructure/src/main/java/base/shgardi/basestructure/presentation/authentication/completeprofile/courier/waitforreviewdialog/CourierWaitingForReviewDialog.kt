package base.shgardi.basestructure.presentation.authentication.completeprofile.courier.waitforreviewdialog

import android.content.Context
import android.view.View
import base.shgardi.basestructure.R
import base.shgardi.basestructure.presentation.dialogs.ShgardiStyleDialog

class CourierWaitingForReviewDialog(context: Context) : ShgardiStyleDialog(context) {

    override val iconRes: Int
        get() = R.drawable.ic_deactive_courier
    override val titleStyle: TextStyle
        get() = TextStyle(visibility = View.GONE)
    override val subTitleStyle: TextStyle
        get() = TextStyle(textRes = R.string.dialog_subtitle_courier_under_review)
    override val messageStyle: TextStyle
        get() = TextStyle(textRes = R.string.dialog_message_courier_under_review)
    override val doneBtnStyle: DialogButtonStyle
        get() = DialogButtonStyle(textRes = R.string.confirm)
}