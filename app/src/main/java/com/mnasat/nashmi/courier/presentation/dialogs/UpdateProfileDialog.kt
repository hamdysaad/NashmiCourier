package com.mnasat.nashmi.courier.presentation.dialogs

import android.app.Dialog
import android.content.Context
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import com.mnasat.nashmi.courier.R
import kotlinx.android.synthetic.main.dialog_update_profile.*

object UpdateProfileDialog {

    var dialog: Dialog? = null

    fun showDialog(context: Context, forceUpdate: Boolean? = false, navigateToCompleteProfile: (() -> Unit)? = null) {

        try {
            if(dialog == null){
                dialog = Dialog(context)
                dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
                dialog?.setContentView(R.layout.dialog_update_profile)

                dialog?.btnCompleteProfile?.setOnClickListener {
                    dialog?.dismiss()
                    navigateToCompleteProfile?.invoke()
                }

                if (forceUpdate == true) dialog?.ivCloseDialog?.visibility = View.GONE

                dialog?.ivCloseDialog?.setOnClickListener {
                    dialog?.dismiss()
                }

                dialog?.setCancelable(forceUpdate == false)

                val window = dialog?.window
                window?.setLayout(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                )
                window?.setGravity(Gravity.BOTTOM)
                //window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
                window?.setWindowAnimations(R.style.DialogAnimationSlideUp)
            }

            if (dialog?.isShowing == false)
                dialog?.show()

        }catch (ex : Exception){
            ex.printStackTrace()
        }



    }
}



