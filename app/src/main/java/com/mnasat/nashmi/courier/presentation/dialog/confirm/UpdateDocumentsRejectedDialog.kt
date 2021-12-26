package com.mnasat.nashmi.courier.presentation.dialog.confirm

import android.content.Context
import android.view.View
import com.mnasat.nashmi.courier.R

class UpdateDocumentsRejectedDialog(val reason : String, context: Context) : ConfirmDialogBase(context) {


    override fun setDesc() {
        binding?.tvDesc?.text = reason
    }

    override fun setTitle() {
        binding?.tvTitle?.text = context.getString(R.string.update_document_rejected)
    }

    override fun setIcon() {
        binding?.ivIcon?.setImageResource(R.drawable.update_document_rejected)
    }

    override fun showDescription() {
        binding?.tvDesc?.visibility = View.VISIBLE
    }

    override fun setDoneButtonText() {
        binding?.btnConfirmClaim?.text = context.getString(R.string.string_ok)
    }
}
