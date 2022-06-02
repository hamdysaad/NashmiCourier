package com.mnasat.nashmi.courier.presentation.dialogs

import android.annotation.SuppressLint
import android.app.Activity
import android.app.Dialog
import android.view.Gravity
import android.view.ViewGroup
import android.view.Window
import android.widget.ImageView
import base.shgardi.basestructure.utils.setImage
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.authentication.CompleteProfilePrefs
import kotlinx.android.synthetic.main.dialog_review_success.*
import kotlinx.android.synthetic.main.layout_courier_image.*

@SuppressLint("StaticFieldLeak")
object ReviewSuccessDialog {

    var dialog: Dialog? = null
    var activity: Activity? = null

    fun showDialog(
        context: Activity,
        name: String? = "",
        image: String? = "",
        callback: (() -> Unit)? = null
    ) {

        try {
            activity = context
            if (dialog == null) {
                dialog = Dialog(context)
                dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
                dialog?.setContentView(R.layout.dialog_review_success)


                dialog?.tvReviewSuccess?.text =
                    String.format(context.getString(R.string.welcome_message_review_success), name)
                setImage(
                    image, (dialog?.iv_courier_image as? ImageView)
                        ?: return, context
                )
                dialog?.btnConfirm?.text = context.getString(R.string.start_shgardi)
                // dialog?.tvDialogTitle?.text = context.getString(R.string.welcome_to_shgardi)


                dialog?.btnConfirm?.setOnClickListener {
                    dialog?.dismiss()
                }

                dialog?.ivCloseDialog?.setOnClickListener {
                    dialog?.dismiss()
                }
                dialog?.setOnDismissListener {
                    setIsSeen()
                    callback?.invoke()
                }

                val window = dialog?.window
                window?.setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
                window?.setGravity(Gravity.BOTTOM)
                //  window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
                window?.setWindowAnimations(R.style.DialogAnimationSlideUp)
            }

            if (dialog?.isShowing == false && !context.isFinishing)
                dialog?.show()

        } catch (ex: Exception) {
            ex.printStackTrace()
            callback?.invoke()
        }
    }

    fun setIsSeen() = CompleteProfilePrefs.saveStatus(
        CompleteProfilePrefs.LoginStatus(
            isFirstLogin = true,
            isSeen = true
        )
    )

    fun isShowingDismiss() {
        try {
            if (dialog?.isShowing == true && activity?.isFinishing == false)
                dialog?.dismiss()
        } catch (e: Exception) {

        }
    }

}