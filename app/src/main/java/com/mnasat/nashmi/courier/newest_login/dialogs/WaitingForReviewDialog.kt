package com.mnasat.nashmi.courier.newest_login.dialogs

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.ViewGroup
import android.view.Window
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.mnasat.nashmi.courier.R
import kotlinx.android.synthetic.main.dialog_waiting_for_review.*

object WaitingForReviewDialog {

    var dialog: BottomSheetDialog? = null

    fun showDialog(context: Context) {

        dialog = BottomSheetDialog(context)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setContentView(R.layout.dialog_waiting_for_review)

        dialog?.btnConfirm?.setOnClickListener {
            dialog?.dismissWithAnimation
        }

        dialog?.ivCloseDialog?.setOnClickListener {
            dialog?.dismissWithAnimation
        }

        val window = dialog?.window
        window?.setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        )
        window?.setGravity(Gravity.BOTTOM)
        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window?.setWindowAnimations(R.style.DialogAnimationSlideUp)

        if (dialog?.isShowing == false)
            dialog?.show()

    }
}



