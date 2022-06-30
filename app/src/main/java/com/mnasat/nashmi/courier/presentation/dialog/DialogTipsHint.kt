package com.mnasat.nashmi.courier.presentation.dialog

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
import com.mnasat.nashmi.courier.databinding.DialogTipsHintBinding

class DialogTipsHint {
    var dialog: Dialog? = null
    var binding: DialogTipsHintBinding? = null

    fun showDialog(
        context: Context,
        mCallback: (() -> Unit)? = null
    ) {
        dialog = Dialog(context)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setCancelable(false)

        binding = DataBindingUtil.inflate(
            LayoutInflater.from(context),
            R.layout.dialog_tips_hint, null, false
        )

        dialog?.setContentView(binding?.root!!)

        val window = dialog?.window
        window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )
        window?.setGravity(Gravity.CENTER)
        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window?.setWindowAnimations(R.style.DialogAnimationPopUp)

        if (dialog?.isShowing == false)
            dialog?.show()

        binding?.ivClose?.setOnClickListener {
            mCallback?.invoke()
            dialog?.dismiss()
        }

        binding?.btnOk?.setOnClickListener {
            mCallback?.invoke()
            dialog?.dismiss()
        }
    }

}