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

    fun showDialog(context: Context, reviewType: ReviewSuccessVariation) {

        dialog = BottomSheetDialog(context)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setContentView(R.layout.dialog_review_success)

        when (reviewType) {
            is ReviewSuccessVariation.WelcomeToShgardi -> {
                dialog?.tvReviewSuccess?.text = String.format(context.getString(R.string.welcome_message_review_success), reviewType.name)
                setImage(reviewType.image, (dialog?.iv_courier_image as? ImageView)
                        ?: return, context)
                dialog?.btnConfirm?.text = context.getString(R.string.start_shgardi)
                dialog?.tvDialogTitle?.text = context.getString(R.string.welcome_to_shgardi)


            }
            is ReviewSuccessVariation.ReviewedSuccessfully -> {
                dialog?.tvReviewSuccess?.text = context.getString(R.string.profile_reviewed_successfully)
                setImage(reviewType.image, (dialog?.iv_courier_image as? ImageView)
                        ?: return, context)
                dialog?.btnConfirm?.text = context.getString(R.string.confirm)
                dialog?.tvDialogTitle?.text = context.getString(R.string.congratulation)
            }
        }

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

    sealed class ReviewSuccessVariation {
        class WelcomeToShgardi(val name: String? = null, val image: String? = null) : ReviewSuccessVariation()
        class ReviewedSuccessfully(val image: String? = null) : ReviewSuccessVariation()
    }
}