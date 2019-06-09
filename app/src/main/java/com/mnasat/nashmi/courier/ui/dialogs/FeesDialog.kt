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
import com.mnasat.nashmi.courier.R

/**
 * Created by Shehab on 10/03/2018.
 */

class FeesDialog : View.OnClickListener {

    internal var context: Context? = null
    var dialog: Dialog? = null
    var btnClose: Button? = null

    fun showDialog(activity: Activity) {
        dialog = Dialog(activity)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setCancelable(false);
        dialog?.setContentView(R.layout.logout_dialog)

        btnClose = dialog?.findViewById(R.id.btnClose)
        btnClose?.setOnClickListener(this)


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
            R.id.btnClose -> {
                dialog?.dismiss()
            }

        }
    }
}


