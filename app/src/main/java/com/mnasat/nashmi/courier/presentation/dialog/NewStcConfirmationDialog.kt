package com.mnasat.nashmi.courier.presentation.dialog

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.Window
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.ui.fragment.wallet.CommisionModel
import kotlinx.android.synthetic.main.new_stc_confirmation_dialog.*

class NewStcConfirmationDialog(val activity: Activity) {

    var dialog: BottomSheetDialog? = null

    var yesCallback: (() -> Unit)? = null
    var noCallback: (() -> Unit)? = null

    var context: Context? = null

    init {
        init()
    }

    fun init() {
        dialog = BottomSheetDialog(activity)
        context = activity
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setContentView(R.layout.new_stc_confirmation_dialog)
        dialog?.setCancelable(true)

        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog?.btnYes?.setOnClickListener {
            yesCallback?.invoke()
            dialog?.setOnDismissListener(null)
            dialog?.dismiss()
        }
        dialog?.btnNo?.setOnClickListener {
            noCallback?.invoke()
            dialog?.dismiss()
        }


        dialog?.setOnDismissListener {
            noCallback?.invoke()
        }


    }

    fun showDialog(phoneNumber:String?, commisionModel: CommisionModel?, yesCallback: (() -> Unit)?, noCallback: (() -> Unit)?) {
        this.yesCallback = yesCallback
        this.noCallback = noCallback

        dialog?.descTV?.text = phoneNumber
        dialog?.tvTransferAmount?.text = "${commisionModel?.transactionValue} ${context?.getString(R.string.sar)}"
        dialog?.tvTransactionFees?.text = "${commisionModel?.transactionAmountFees} ${context?.getString(R.string.sar)}"
        dialog?.tvFinalWithdrawalAmount?.text = "${commisionModel?.transactionValue?.plus(commisionModel?.transactionAmountFees ?: 0.0)} ${context?.getString(R.string.sar)}"
        dialog?.tvTransactionVat?.text  = String.format(context?.getString(R.string.in_addition_to_transaction_fees).orEmpty(),commisionModel?.commision?.toString()?.plus("%") )

        if (!activity.isFinishing)
            if (dialog?.isShowing == false)
                dialog?.show()
    }
}