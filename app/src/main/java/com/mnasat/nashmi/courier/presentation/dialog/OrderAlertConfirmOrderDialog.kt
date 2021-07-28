package com.mnasat.nashmi.courier.presentation.dialog

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import android.widget.TextView
import com.mnasat.nashmi.courier.R

/**
 * Created by Shehab on 12/04/2019.
 */


open class OrderAlertConfirmOrderDialog(var context: Context) {
    var dialog: Dialog? = null


    var btnConfirm: Button? = null
    var tvMessage: TextView? = null

    var mListener: OrderAlertDialogInterface? = null



    open fun showDialog(listener: OrderAlertDialogInterface? = null) {
        if (dialog?.isShowing == true)
            return
        mListener = listener
        dialog = Dialog(context)

        dialog?.window?.setGravity(Gravity.CENTER)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setContentView(R.layout.dialog_confirm_client_finish_order)
        dialog?.setCancelable(false)
        btnConfirm = dialog?.findViewById(R.id.btnConfirmClaim)
        tvMessage = dialog?.findViewById(R.id.tvDesc)
        setMessage(context)
        btnConfirm?.setOnClickListener {
            mListener?.onDialogConfirmed()
            dialog?.dismiss()
        }

        dialog?.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog?.window!!.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        dialog?.show()

    }

    open fun setMessage(context: Context) {
        tvMessage?.text = context.getString(R.string.confirm_client_message)
    }

    interface OrderAlertDialogInterface {
        fun onDialogConfirmed()
    }


}
