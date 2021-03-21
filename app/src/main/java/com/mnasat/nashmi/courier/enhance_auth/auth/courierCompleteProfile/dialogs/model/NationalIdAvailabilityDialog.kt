package com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.dialogs.model

import android.content.Context
import android.view.Gravity
import android.view.ViewGroup
import android.view.Window
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.mnasat.nashmi.courier.R
import kotlinx.android.synthetic.main.dialog_national_id_not_available.*

object NationalIdAvailabilityDialog {

    var dialog: BottomSheetDialog? = null

    fun showDialog(
            context: Context,
            numberEncrypted: String? = "",
            navigateToLogin: (() -> Unit)? = null
    ) {

        dialog = BottomSheetDialog(context)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setContentView(R.layout.dialog_national_id_not_available)

        dialog?.btnConfirm?.setOnClickListener {
            navigateToLogin?.invoke()
            dialog?.dismiss()
        }

        dialog?.tvNationalIdNumber?.text =
                String.format(
                        context.getString(R.string.sorry_this_id_number_is_already_used_by_another_account_the_used_phone_number_s),
                        numberEncrypted
                )

        val window = dialog?.window
        window?.setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        )
        window?.setGravity(Gravity.BOTTOM)
        dialog?.setCancelable(false)
        // window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window?.setWindowAnimations(R.style.DialogAnimationSlideUp)

        if (dialog?.isShowing == false)
            dialog?.show()

    }
}



