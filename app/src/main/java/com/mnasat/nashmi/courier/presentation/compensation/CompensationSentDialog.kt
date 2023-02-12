package com.mnasat.nashmi.courier.presentation.compensation

import android.app.Activity
import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.Window
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.DialogCompensationSuccessBinding

class CompensationSentDialog {

    interface ClickOkListener {
        fun onClickOkNumber()
    }

    fun showDialog(activity: Activity, compensationNumber: String, listener: ClickOkListener) {
        val dialog = Dialog(activity)
        val binding = DialogCompensationSuccessBinding.inflate(
            LayoutInflater.from(
                activity
            ), null, false
        )

        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(true)
        dialog.setContentView(binding.root)

        val window = dialog.window
        window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        )
        window?.setGravity(Gravity.CENTER)
        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window?.setWindowAnimations(R.style.DialogAnimationPopUp)
        dialog.show()

        binding.tvCompensationSuccessDialog.text =
            binding.tvCompensationSuccessDialog.text.toString().plus(" ").plus(compensationNumber)

        binding.btnOkCompensationSuccess.setOnClickListener {
            dialog.dismiss()
            listener.onClickOkNumber()
        }
    }


}


