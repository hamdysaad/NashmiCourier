package com.mnasat.nashmi.courier.presentation.premiumProgram.dialog

import android.app.Dialog
import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.Window
import androidx.databinding.DataBindingUtil
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.DialogPremiumApplicationPopupBinding

class DialogPremiumDone {

    var dialog: Dialog? = null
    var binding: DialogPremiumApplicationPopupBinding? = null

    fun showDialog(
        context: Context,
        mCallback: (() -> Unit)? = null
    ) {
        dialog = Dialog(context, android.R.style.Theme_Black_NoTitleBar_Fullscreen)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setContentView(R.layout.dialog_premium_region_selection)
        dialog?.setCancelable(false)

        binding = DataBindingUtil.inflate(
            LayoutInflater.from(context),
            R.layout.dialog_premium_application_popup, null, false
        )

        dialog?.setContentView(binding?.root!!)

        val window = dialog?.window
        window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )

        if (dialog?.isShowing == false)
            dialog?.show()

        binding?.ivClose?.setOnClickListener {
            mCallback?.invoke()
            dialog?.dismiss()
        }
    }
}