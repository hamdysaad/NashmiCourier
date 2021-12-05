package com.mnasat.nashmi.courier.presentation.waitforreview

import android.annotation.SuppressLint
import android.app.Activity
import android.app.Dialog
import android.view.Gravity
import android.view.ViewGroup
import android.view.Window
import com.mnasat.nashmi.courier.R
import kotlinx.android.synthetic.main.dialog_waiting_for_review.*

@SuppressLint("StaticFieldLeak")
object WaitingForReviewDialog {

    var dialog: Dialog? = null
    var activity: Activity? = null
    fun showDialog(context: Activity, callback: (() -> Unit)? = null) {

        try {
            activity = context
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
                window?.setWindowAnimations(R.style.DialogAnimationSlideUp)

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
        }catch (ex : Exception){
            ex.printStackTrace()
        }



    }

    fun isShowingDismiss() {
        if (dialog?.isShowing == true && activity?.isFinishing == false)
            dialog?.dismiss()
    }
}



