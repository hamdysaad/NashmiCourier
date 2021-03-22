package com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.dialogs

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.view.Gravity
import android.view.ViewGroup
import android.view.Window
import com.mnasat.nashmi.courier.R
import kotlinx.android.synthetic.main.dialog_waiting_for_review.*

class WaitingForReviewDialog {

    var dialog: Dialog? = null

    fun showDialog(context: Activity, callback: (() -> Unit)? = null ) {

        if (dialog == null) {
            dialog = Dialog(context)
            dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
            dialog?.setContentView(R.layout.dialog_waiting_for_review)
            val window = dialog?.window
            window?.setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            )
            window?.setGravity(Gravity.BOTTOM)
            // window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            window?.setWindowAnimations(base.shgardi.basestructure.R.style.DialogAnimationSlideUp)

            dialog?.btnConfirm?.setOnClickListener {
                dialog?.dismiss()
            }

            dialog?.ivCloseDialog?.setOnClickListener {
                dialog?.dismiss()
            }
            dialog?.setOnDismissListener {
                callback?.invoke()
            }
        }

        if (dialog?.isShowing == false && !context.isFinishing)
            dialog?.show()

    }


    fun dismiss(){
        dialog?.dismiss()
    }
}


