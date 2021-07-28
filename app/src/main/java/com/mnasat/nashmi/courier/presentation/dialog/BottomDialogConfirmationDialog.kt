package com.mnasat.nashmi.courier.presentation.dialog

import android.app.Activity
import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.*
import androidx.core.content.ContextCompat
import androidx.databinding.DataBindingUtil
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.BottomConfirmationLayoutBinding

/**
 * Created by Shehab on 10/03/2018.
 */

object BottomDialogConfirmationDialog {

    fun showDialog(activity: Activity,
                   title: String,
                   description: String,
                   onYesClickCallback: () -> Unit,
                   onNoClickCallback: () -> Unit,
                   icon: Int? = null) {


        val dialog = Dialog(activity)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setCancelable(false);


        val binding = DataBindingUtil.inflate<BottomConfirmationLayoutBinding>(
                LayoutInflater.from(activity),
                R.layout.bottom_confirmation_layout,
                null,
                false)

        binding.title = title
        binding.desc = description
        binding.icon = icon?.let { ContextCompat.getDrawable(activity , it) }
        binding.bottomDialogConfirm = object : BottomDialogConfirmCallback {

            override fun onCloseClick() {
                dialog.dismiss()

            }

            override fun onYesClick() {
                onYesClickCallback.invoke()
                dialog.dismiss()

            }

            override fun onNoClick() {
                onNoClickCallback.invoke()
                dialog.dismiss()
            }
        }

        dialog.setContentView(binding.root)

        val window = dialog.window
        window?.setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        )
        window?.setGravity(Gravity.BOTTOM)
        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window?.setWindowAnimations(R.style.DialogAnimation)
        dialog.show()
    }

}

interface BottomDialogConfirmCallback {
    fun onCloseClick()

    fun onYesClick()

    fun onNoClick()
}


