package base.shgardi.basestructure.presentation.dialogs

import android.content.Context
import base.shgardi.basestructure.R

class UnSuspendDialog(context: Context) : ShgardiStyleDialog(context) {

    override val iconRes: Int
        get() = R.drawable.ic_timeup

    override val titleStyle: TextStyle
        get() = TextStyle(R.string.account_is_active)

    override val subTitleStyle: TextStyle
        get() = TextStyle(R.string.label_congrats)

    override val messageStyle: TextStyle
        get() = TextStyle(R.string.message_un_suspend)

    override val doneBtnStyle: DialogButtonStyle
        get() = DialogButtonStyle(R.string.done)

}