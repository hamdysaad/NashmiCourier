package shgardi.finance.wallet.presentation.withdraw.stc

import android.os.Bundle
import android.view.Gravity
import android.view.Window
import androidx.fragment.app.setFragmentResult
import androidx.navigation.fragment.navArgs
import com.shgardi.basecore.presentation.bases.BaseDialogNew
import shgardi.finance.wallet.R
import shgardi.finance.wallet.databinding.StcConfirmationDialogBinding


class StcConfirmationDialog : BaseDialogNew<StcConfirmationDialogBinding>() {

    private val args: StcConfirmationDialogArgs by navArgs()

    override fun setUpViews() {
        binding.descTV.text = args.phoneNumber

        binding.tvTransferAmount.text = args.transactionAmount.toString()
            .plus(requireActivity().getString(R.string.currency_unit))

        binding.tvTransactionFees.text =
            args.transactionFeesAmount.toString().plus(context?.getString(R.string.currency_unit))

        binding.tvTransactionVat.text = String.format(
            context?.getString(R.string.transaction_fees).orEmpty(),
            args.transactionFees.toString().plus("%")
        )

        binding.tvFinalWithdrawalAmount.text =
            args.transactionAmount.plus(args.transactionFeesAmount).toString()
                .plus(" ${requireActivity().getString(R.string.currency_unit)}")


    }

    override fun setupObserver() {
        binding.btnNo.setOnClickListener { dismiss() }
        binding.btnYes.setOnClickListener {
            val bundle = Bundle()
            bundle.putString("action", "start_with_draw")
            setFragmentResult("action", bundle)
            dismiss()
        }
    }

    override fun getLayoutId(): Int = R.layout.stc_confirmation_dialog

    override fun getTheme(): Int = R.style.PauseBottomDialog

    override fun updateLayoutParams() {
        val params = dialog!!.window!!.attributes
        params.gravity = Gravity.BOTTOM
        dialog!!.window!!.attributes = params
        dialog!!.window!!.requestFeature(Window.FEATURE_NO_TITLE)
        dialog?.setCancelable(true)
        dialog?.setCanceledOnTouchOutside(true)
    }
}