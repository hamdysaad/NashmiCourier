package shgardi.finance.wallet.presentation.withdraw.stc

import android.os.Bundle
import android.view.Gravity
import android.view.Window
import androidx.core.content.ContextCompat
import androidx.fragment.app.setFragmentResult
import androidx.navigation.fragment.navArgs
import base.coreresource.BaseColors
import base.coreresource.BaseStyles
import com.shgardi.basecore.presentation.bases.BaseDialogNew
import com.shgardi.network.Status
import shgardi.finance.wallet.R
import base.coreresource.BaseCoreRes as BaseR
import shgardi.finance.wallet.databinding.ClaimSuccessDialogBinding

class ClaimSuccessDialog : BaseDialogNew<ClaimSuccessDialogBinding>() {

    private val args: ClaimSuccessDialogArgs by navArgs()

    override fun setUpViews() {
        when (args.type) {
            Status.SUCCESS.ordinal -> {
                binding.tvStatus.setTextColor(
                    ContextCompat.getColor(
                        requireActivity(),
                        BaseColors.black
                    )
                )
                binding.tvStatus.text = requireActivity().getString(R.string.pending_request)
                binding.tvDesc.text =
                    requireActivity().getString(R.string.money_valid_for_withdrawal)
                        .plus("\n ${requireActivity().getString(R.string.tranfer_amount)} ${args.amount}")

                binding.ivSatus.setImageResource(R.drawable.transaction_pending)
            }
            Status.ERROR.ordinal -> {
                binding.tvStatus.setTextColor(
                    ContextCompat.getColor(
                        requireActivity(),
                        BaseColors.red_new2
                    )
                )
                binding.tvStatus.text = requireActivity().getString(R.string.money_not_sent)
                binding.tvDesc.text =
                    args.errorString
                binding.ivSatus.setImageResource(R.drawable.ic_claim_error)
            }
        }
    }

    override fun setupObserver() {
        binding.btnConfirmClaim.setOnClickListener {
            val bundle = Bundle()
            bundle.putString("action", "wallet")
            setFragmentResult("action", bundle)
            dismiss()
        }
    }

    override fun getLayoutId(): Int = R.layout.claim_success_dialog

    override fun getTheme(): Int = BaseStyles.PauseDialog

    override fun updateLayoutParams() {
        val params = dialog!!.window!!.attributes
        params.gravity = Gravity.CENTER
        dialog!!.window!!.attributes = params
        dialog!!.window!!.requestFeature(Window.FEATURE_NO_TITLE)
        dialog?.setCancelable(true)
        dialog?.setCanceledOnTouchOutside(true)
    }
}