package com.mnasat.nashmi.courier.ui.dialogs

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import android.widget.ImageView
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.mnasat.nashmi.courier.R

/**
 * Created by Shehab on 10/03/2018.
 */

object LogoutDialog : View.OnClickListener {

    interface LogoutDialogListener {
        fun onLogout()
    }

    var mListener: LogoutDialogListener? = null

    internal var context: Context? = null
    var dialog: BottomSheetDialog? = null
    var btnNo: Button? = null
    var btnYes: Button? = null
    var ivClose: ImageView? = null

    fun showDialog(activity: Activity, logoutDialogListener: LogoutDialogListener) {
        dialog = BottomSheetDialog(activity)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
       // dialog?.setCancelable(false);
        dialog?.setContentView(R.layout.layout_new_sign_out)
        mListener = logoutDialogListener

        btnYes = dialog?.findViewById(R.id.btnSignOut)
        btnNo = dialog?.findViewById(R.id.btnCancel)
        ivClose = dialog?.findViewById(R.id.ivCloseDialog)

        btnNo?.setOnClickListener(this)
        btnYes?.setOnClickListener(this)
        ivClose?.setOnClickListener(this)

        val window = dialog?.window
        window?.setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        )
        window?.setGravity(Gravity.BOTTOM)
        //window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        window?.setWindowAnimations(R.style.DialogAnimation)
        if(dialog?.isShowing == false)
        dialog?.show()
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.btnSignOut -> {
                mListener?.onLogout()
                dialog?.dismiss()
            }
            R.id.btnCancel -> {
                dialog?.dismiss()
            }
            R.id.ivCloseDialog -> {
                dialog?.dismiss()
            }
        }
    }
}


