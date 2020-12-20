package com.mnasat.nashmi.courier.ui.dialogs

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.view.Gravity
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.RequiresApi
import com.mnasat.nashmi.courier.R
import kotlinx.android.synthetic.main.claim_reponse_dialog.*

/**
 * Created by Shehab on 12/04/2019.
 */


class OrderAlertConfirmOrderDialog (var context: Context){
    var dialog: Dialog? = null


    var btnConfirm: Button? = null

    var mListener: OrderAlertDialogInterface? = null

    fun showDialog(listener: OrderAlertDialogInterface ? = null) {
        mListener = listener
        dialog = Dialog(context)
        dialog?.window?.setGravity(Gravity.CENTER)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setContentView(R.layout.dialog_confirm_client_finish_order)
        dialog?.setCancelable(true)
        btnConfirm = dialog?.findViewById(R.id.btnConfirmClaim)
        btnConfirm?.setOnClickListener {
            mListener?.onDialogConfirmed()
            dialog?.dismiss()
        }

        dialog?.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog?.window!!.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        dialog?.show()

    }

    interface OrderAlertDialogInterface{
        fun onDialogConfirmed()
    }


}
