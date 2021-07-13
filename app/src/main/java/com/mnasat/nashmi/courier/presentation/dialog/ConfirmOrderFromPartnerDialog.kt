package com.mnasat.nashmi.courier.presentation.dialog

import android.content.Context
import com.mnasat.nashmi.courier.R

class ConfirmOrderFromPartnerDialog(context: Context) : OrderAlertConfirmOrderDialog(context) {

    override fun setMessage(context: Context) {
        tvMessage?.text = context.getString(R.string.confirm_partner_order)
    }

}
