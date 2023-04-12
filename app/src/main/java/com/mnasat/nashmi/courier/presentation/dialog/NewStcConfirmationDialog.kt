package com.mnasat.nashmi.courier.presentation.dialog

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.view.LayoutInflater
import android.view.Window
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.NewStcConfirmationDialogBinding
import com.mnasat.nashmi.courier.presentation.models.CommisionModel

class NewStcConfirmationDialog(val activity: Activity) {

    var dialog: BottomSheetDialog? = null

    var yesCallback: (() -> Unit)? = null
    var noCallback: (() -> Unit)? = null

    var context: Context? = null

    lateinit var binding: NewStcConfirmationDialogBinding

    init {

        init()
    }

    fun init() {
        binding = NewStcConfirmationDialogBinding.inflate(
            LayoutInflater.from(activity), null, false
        )
        dialog = BottomSheetDialog(activity)
        context = activity
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setContentView(binding.root)
        dialog?.setCancelable(true)

        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        binding.btnYes.setOnClickListener {
            yesCallback?.invoke()
            dialog?.setOnDismissListener(null)
            dialog?.dismiss()
        }
        binding.btnNo.setOnClickListener {
            noCallback?.invoke()
            dialog?.dismiss()
        }


        dialog?.setOnDismissListener {
            noCallback?.invoke()
        }


    }

    fun showDialog(
        phoneNumber: String?,
        commissionModel: CommisionModel?,
        yesCallback: (() -> Unit)?,
        noCallback: (() -> Unit)?
    ) {
        this.yesCallback = yesCallback
        this.noCallback = noCallback

        binding.descTV.text = phoneNumber
        binding.tvTransferAmount.text =
            "${commissionModel?.transactionValue} ${context?.getString(R.string.sar)}"
        binding.tvTransactionFees.text =
            "${commissionModel?.transactionAmountFees} ${context?.getString(R.string.sar)}"
        binding.tvFinalWithdrawalAmount.text =
            "${commissionModel?.transactionValue?.plus(commissionModel.transactionAmountFees)} ${
                context?.getString(R.string.sar)
            }"
        binding.tvTransactionVat.text = String.format(
            context?.getString(R.string.transaction_fee).orEmpty(),
            commissionModel?.commision?.toString()?.plus("%")
        )

        if (!activity.isFinishing) if (dialog?.isShowing == false) dialog?.show()
    }
}