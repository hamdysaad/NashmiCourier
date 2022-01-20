package com.mnasat.nashmi.courier.presentation.dialog.confirm

import android.content.Context
import android.view.View
import com.mnasat.nashmi.courier.R


class ConfirmSaveDocumentsDialog(context: Context) : ConfirmDialogBase(context) {


    override fun setDesc() {
        binding?.tvDesc?.text = ""
    }

    override fun setTitle() {
        binding?.tvTitle?.text = context.getString(R.string.confirm_save_documents)
    }

    override fun setIcon() {
        binding?.ivIcon?.setImageResource(R.drawable.confirm_save_document)
    }

    override fun showCancelButton() {
        binding?.btnCancelClaim?.visibility = View.VISIBLE
    }

}
