package shgardi.finance.wallet.presentation.dialogs

import android.app.Activity
import android.app.Dialog
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import shgardi.finance.wallet.R

class WithDrawServiceNotAvailableDialog {
        var dialog: Dialog? = null
        lateinit var btnConfirmDialog: Button


        fun showDialog(activity : Activity) {
            dialog = Dialog(activity)
            dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
            dialog?.setContentView(R.layout.layout_withdraw_service_not_available_dialog)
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