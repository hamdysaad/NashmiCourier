package com.mnasat.nashmi.courier.presentation.waitforreview

import android.app.Activity
import android.app.Dialog
import base.shgardi.basestructure.presentation.authentication.completeprofile.courier.waitforreviewdialog.WaitingForReviewDialog

object WaitingForReviewDialogWrapper {

    private var dialog: Dialog? = null

    fun showDialog(activity: Activity) {
        dialog = WaitingForReviewDialog.showDialog(activity) {
            dialog = null
        }
    }

    fun dismiss() {
        if (dialog?.isShowing == true) {
            dialog?.dismiss()
        }
    }

}



