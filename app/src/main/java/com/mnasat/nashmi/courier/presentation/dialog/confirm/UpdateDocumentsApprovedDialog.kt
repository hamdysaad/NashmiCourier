package com.mnasat.nashmi.courier.presentation.dialog.confirm

import android.content.Context
import android.view.View
import com.mnasat.nashmi.courier.R

class UpdateDocumentsApprovedDialog(context: Context) : ConfirmDialogBase(context) {


    override fun setDesc() {
        binding?.tvDesc?.text = ""
    }

    override fun setTitle() {
        binding?.tvTitle?.text = context.getString(R.string.update_document_approved)
    }

    override fun setIcon() {
        binding?.ivIcon?.setImageResource(R.drawable.update_document_rejected)
    }

}
