package shgardi.finance.wallet.presentation.bankaccounts

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Gravity
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import android.widget.TextView
import shgardi.finance.wallet.R


class DeleteBankAccountDialog {
    var dialog: Dialog? = null
    var context: Context? = null

    var btnConfirm: Button? = null
    var btnCancel: Button? = null
    var tvStatus: TextView? = null

    private lateinit var mListener: DeleteBankAccountDialogListener

    fun showDialog(activity: Activity, listener: DeleteBankAccountDialogListener) {
        dialog = Dialog(activity)
        context = activity
        dialog?.window?.setGravity(Gravity.CENTER)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setContentView(R.layout.delete_bank_account_dialog)

        dialog?.setCancelable(true)
        mListener = listener
        btnConfirm = dialog?.findViewById(R.id.btnConfirmDelete)
        btnCancel = dialog?.findViewById(R.id.btnCancelDelete)


        btnConfirm?.setOnClickListener {
            dialog?.dismiss()
            mListener.onDialogConfirmed()
        }

        btnCancel?.setOnClickListener {
            dialog?.dismiss()
        }
        dialog?.window!!.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog!!.window!!.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

        dialog?.show()

    }
    interface DeleteBankAccountDialogListener {
        fun onDialogConfirmed()
    }

}
