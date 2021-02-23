package com.mnasat.nashmi.courier.newest_login.dialogs

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.ViewGroup
import android.view.Window
import android.widget.ImageView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.utilis.setImage
import kotlinx.android.synthetic.main.dialog_review_success.*
import kotlinx.android.synthetic.main.layout_courier_image.*

object ReviewSuccessDialog {
    var dialog: BottomSheetDialog? = null

    fun showDialog(context: Context, name: String? = null, image: String? = null) {

        dialog = BottomSheetDialog(context)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setContentView(R.layout.dialog_review_success)

        setImage(image, (dialog?.iv_courier_image as? ImageView) ?: return, context)

        dialog?.tvReviewSuccess?.text = String.format(context.getString(R.string.welcome_message_review_success), name)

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