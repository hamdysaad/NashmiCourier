package com.mnasat.nashmi.courier.presentation.dialog

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.Window
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.DialogUpdateProfileAlertBinding
import com.mnasat.nashmi.courier.presentation.home.main.MainActivity
import com.shgardi.basecore.utils.setSafeOnClickListener

class UpdateProfileAlertDialog {

    var dialog: Dialog? = null
    var orderId: String? = null

    fun showDialog(
        context: Context,
        onAccept: () -> Unit,
        onDismiss: () -> Unit
    ) {
        val binding = DialogUpdateProfileAlertBinding.inflate(
            LayoutInflater.from(context), null, false
        )
        dialog = Dialog(context)
        val dialog = dialog ?: return
        dialog.window?.setGravity(Gravity.CENTER)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(binding.root)
        dialog.setCancelable(false)


        binding.updateBtn.setSafeOnClickListener {
            dialog.dismiss()
            onAccept.invoke()
            MainActivity.instance?.navController?.navigate(R.id.updateVehicleFragment)
        }


        binding.closeIc.setSafeOnClickListener {
            onDismiss.invoke()
            dialog.dismiss()
        }


        dialog.window!!.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.show()
    }
}