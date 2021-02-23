package com.mnasat.nashmi.courier.newest_login.dialogs

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.ViewGroup
import android.view.Window
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.mnasat.nashmi.courier.R
import kotlinx.android.synthetic.main.dialog_update_profile.*

object UpdateProfileDialog {

    var dialog: BottomSheetDialog? = null

    fun showDialog(context: Context, navigateToCompleteProfile: (() -> Unit)? = null) {

        dialog = BottomSheetDialog(context)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setContentView(R.layout.dialog_update_profile)

        dialog?.btnCompleteProfile?.setOnClickListener {
            dialog?.dismissWithAnimation
            navigateToCompleteProfile?.invoke()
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



