package com.mnasat.nashmi.courier.presentation.dialogs

import android.app.Dialog
import android.content.Context
import android.view.*
import base.coreresource.BaseStyles
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.DialogUpdateProfileBinding

object UpdateProfileDialog {

    var dialog: Dialog? = null

    fun showDialog(
        context: Context,
        forceUpdate: Boolean? = false,
        navigateToCompleteProfile: (() -> Unit)? = null
    ) {

        try {
            if (dialog == null) {

                val binding = DialogUpdateProfileBinding.inflate(
                    LayoutInflater.from(context), null, false
                )

                dialog = Dialog(context)
                dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
                dialog?.setContentView(binding.root)

                binding.btnCompleteProfile.setOnClickListener {
                    dialog?.dismiss()
                    navigateToCompleteProfile?.invoke()
                }

                if (forceUpdate == true) binding.ivCloseDialog.visibility = View.GONE

                binding.ivCloseDialog.setOnClickListener {
                    dialog?.dismiss()
                }

                dialog?.setCancelable(forceUpdate == false)

                val window = dialog?.window
                window?.setLayout(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
                window?.setGravity(Gravity.BOTTOM)
                //window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
                window?.setWindowAnimations(BaseStyles.DialogAnimationSlideUp)
            }

            if (dialog?.isShowing == false)
                dialog?.show()

        } catch (ex: Exception) {
            ex.printStackTrace()
        }


    }
}



