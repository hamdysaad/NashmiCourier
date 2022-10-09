package com.mnasat.nashmi.courier.presentation.finance.loyalty.redeem.dialogs

import android.view.*
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.RedeemDialogBinding
import com.mnasat.nashmi.courier.presentation.dialog.BaseDialog
import com.mnasat.nashmi.courier.presentation.utiles.REDEEM_DIALOG_SUCCESS

class RedeemDialog() : BaseDialog<RedeemDialogBinding>() {

    private val args: RedeemDialogArgs by navArgs()

    override fun setUpViews() {
        if (args.type == REDEEM_DIALOG_SUCCESS) {
            binding.tvDialogSuccess.text = getString(R.string.redeemed_point_success)
            binding.icSuccess.setImageResource(R.drawable.ic_success_redeem)
        } else {
            binding.tvDialogSuccess.text = getString(R.string.redeemed_point_failure)
            binding.icSuccess.setImageResource(R.drawable.ic_error_redeem)
        }
        binding.btnOk.setOnClickListener {
            dismiss()
            findNavController().popBackStack(R.id.myPointsFragment, inclusive = false)
        }
    }

    override fun getLayoutId(): Int = R.layout.redeem_dialog

    override fun updateLayoutParams() {
        val params = dialog!!.window!!.attributes
        params.gravity = Gravity.CENTER or Gravity.CENTER_HORIZONTAL
        dialog!!.window!!.attributes = params
        dialog!!.window!!.requestFeature(Window.FEATURE_NO_TITLE)
        dialog?.setCancelable(false)
        dialog?.setCanceledOnTouchOutside(false)

    }

}