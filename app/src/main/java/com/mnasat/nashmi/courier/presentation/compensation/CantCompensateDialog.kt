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
import com.mnasat.nashmi.courier.databinding.DialogCantCompensateBinding
import com.shgardi.basecore.utils.setSafeOnClickListener

class CantCompensateDialog {

    fun showDialog(activity: Activity) {
        val dialog = Dialog(activity)
        val binding = DialogCantCompensateBinding.inflate(
            LayoutInflater.from(activity), null, false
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
        if (!dialog.isShowing)
            dialog.show()


        binding.btnOkCantCompensation.setSafeOnClickListener {
            dialog.dismiss()
        }
    }


}


