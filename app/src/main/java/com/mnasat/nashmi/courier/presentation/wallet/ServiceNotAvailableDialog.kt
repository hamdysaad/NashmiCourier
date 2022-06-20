package com.mnasat.nashmi.courier.presentation.wallet

import android.app.Activity
import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import com.mnasat.nashmi.courier.R

class ServiceNotAvailableDialog {
        var dialog: Dialog? = null
        lateinit var btnConfirmDialog: Button


        fun showDialog(activity : Activity) {
            dialog = Dialog(activity)
            dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
            dialog?.setContentView(R.layout.layout_service_not_available_dialog)
            dialog?.setCancelable(true)

            btnConfirmDialog = dialog?.findViewById(R.id.btnConfirmDialog)!!


            btnConfirmDialog.setOnClickListener {
                dialog?.dismiss()
            }


            dialog?.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            dialog!!.window!!.setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            if (!dialog!!.isShowing)
                dialog?.show()
        }


    }