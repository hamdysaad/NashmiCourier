package com.mnasat.nashmi.courier.presentation.dialog.confirm

import android.content.Context
import android.view.View
import com.mnasat.nashmi.courier.R

class DocumentsChangeSuccessfullyDialog(context: Context) : ConfirmDialogBase(context) {


    override fun setDesc() {
        binding?.tvDesc?.text = ""
    }

    override fun setTitle() {
        binding?.tvTitle?.text = context.getString(R.string.update_will_review)
    }

    override fun setIcon() {
        binding?.ivIcon?.setImageResource(R.drawable.documents_will_reviewed)
    }

    override fun setDoneButtonText() {
        binding?.btnConfirmClaim?.text = context.getString(R.string.done)
    }

}
