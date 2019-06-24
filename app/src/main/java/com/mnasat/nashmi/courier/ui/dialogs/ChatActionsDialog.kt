package com.mnasat.nashmi.courier.ui.dialogs

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import android.widget.ImageView
import com.mnasat.nashmi.courier.R

/**
 * Created by Shehab on 10/03/2018.
 */

class ChatActionsDialog : View.OnClickListener {

    interface LogoutDialogListener {
        fun onLogout()
    }

    var mListener: LogoutDialogListener? = null

    internal var context: Context? = null
    var dialog: Dialog? = null
    var btnNo: Button? = null
    var btnYes: Button? = null
    var ivClose: ImageView? = null

    fun showDialog(activity: Activity, logoutDialogListener: LogoutDialogListener) {
        dialog = Dialog(activity)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setCancelable(false);
        dialog?.setContentView(R.layout.bottom_sheet_chat_actions)
        mListener = logoutDialogListener

        btnYes = dialog?.findViewById(R.id.btnYes)
        btnNo = dialog?.findViewById(R.id.btnNo)
        ivClose = dialog?.findViewById(R.id.ivClose)

        btnNo?.setOnClickListener(this)
        btnYes?.setOnClickListener(this)
        ivClose?.setOnClickListener(this)

        val window = dialog?.window
        window?.setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
                )
        window?.setGravity(Gravity.BOTTOM)
        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window?.setWindowAnimations(R.style.DialogAnimation)
        dialog?.show()
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.btnYes -> {
                mListener?.onLogout()
                dialog?.dismiss()
            }
            R.id.btnNo -> {
                dialog?.dismiss()
            }
            R.id.ivClose -> {
                dialog?.dismiss()
            }
        }
    }
}


