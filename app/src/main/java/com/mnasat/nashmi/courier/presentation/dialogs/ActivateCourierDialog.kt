package com.mnasat.nashmi.courier.presentation.dialogs

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.Window
import androidx.databinding.DataBindingUtil
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.DialogActivateCourierBinding

object ActivateCourierDialog {
    var dialog: Dialog? = null
    var binding: DialogActivateCourierBinding? = null

    fun showDialog(context: Context) {
        dialog = Dialog(context)
        binding = DataBindingUtil.inflate(
            LayoutInflater.from(context),
            R.layout.dialog_activate_courier, null, false
        )

        dialog?.window?.setGravity(Gravity.CENTER)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setCancelable(false)
        dialog?.setCanceledOnTouchOutside(true)
        binding?.root?.let { dialog?.setContentView(it) }
        binding?.btnDone?.setOnClickListener {
            dialog?.dismiss()
        }
        binding?.ivCloseDialog?.setOnClickListener {
            dialog?.dismiss()
        }
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog?.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog?.show()

        if (dialog?.isShowing == false) {
            dialog?.show()
        }
    }

}