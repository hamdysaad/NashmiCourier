package com.mnasat.nashmi.courier.presentation.dialog.confirm

import android.content.Context
import com.mnasat.nashmi.courier.R


class ConfirmReceiveStoreDialog(context: Context) : ConfirmDialogBase(context) {


    override fun setDesc() {
        binding?.tvDesc?.text = context.getString(R.string.confirm_client_message)
    }

    override fun setTitle() {
        binding?.tvTitle?.text = context.getString(R.string.confirm_client_message)
    }

    override fun setIcon() {
        binding?.ivIcon?.setImageResource(R.drawable.ic_confirm_receive)
    }

}
