package com.mnasat.nashmi.courier.presentation.authentication

import android.content.Context
import android.view.View
import base.shgardi.basestructure.presentation.dialogs.ShgardiStyleDialog
import com.mnasat.nashmi.courier.R

class CourierActivatedDialog(context: Context) : ShgardiStyleDialog(context) {

    override val iconRes: Int
        get() = R.drawable.ic_face
    override val titleStyle: TextStyle
        get() = TextStyle(visibility = View.GONE)
    override val subTitleStyle: TextStyle
        get() = TextStyle(R.string.congratulationss)
    override val messageStyle: TextStyle
        get() = TextStyle(R.string.text_activated)
    override val doneBtnStyle: DialogButtonStyle
        get() = DialogButtonStyle(textRes = R.string.done)
}