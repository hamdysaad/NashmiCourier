package com.mnasat.nashmi.courier.presentation.dialog.confirm

import android.content.Context
import com.mnasat.nashmi.courier.R


class ConfirmOrderPaidDialog(context: Context) : ConfirmDialogBase(context) {


    override fun setDesc() {
        binding?.tvDesc?.text = context.getString(R.string.paid_electronic)
    }

    override fun setTitle() {
        binding?.tvTitle?.text = context.getString(R.string.paid_electronic)
    }

    override fun setIcon() {
        binding?.ivIcon?.setImageResource(R.drawable.ic_paid_electronic)
    }

}
