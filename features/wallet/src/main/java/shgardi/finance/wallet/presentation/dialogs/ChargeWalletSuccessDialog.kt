package shgardi.finance.wallet.presentation.dialogs

import android.content.Context
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.Window
import base.coreresource.BaseStrings
import com.google.android.material.bottomsheet.BottomSheetDialog
import shgardi.finance.wallet.R
import shgardi.finance.wallet.databinding.WalletChargeSuccessDialogBinding


class ChargeWalletSuccessDialog {

    private var binding: WalletChargeSuccessDialogBinding? = null
    var dialog: BottomSheetDialog? = null
    var context: Context? = null

    fun showDialog(
        context: Context,
        chargeValue: Float?,
        callback: (() -> Unit)? = null
    ) {
        this.context = context
        dialog = BottomSheetDialog(context)
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)

        binding = WalletChargeSuccessDialogBinding.inflate(LayoutInflater.from(context))
        val binding = binding ?: return
        dialog?.setContentView(binding.root)


        val window = dialog?.window
        window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        window?.setGravity(Gravity.BOTTOM)
        binding.chargeAmount.text = chargeValue.toString().plus(context.getString(BaseStrings.currency_unit))

        binding.dismiss.setOnClickListener {
            dialog?.dismiss()
            callback?.invoke()
        }

        if (dialog?.isShowing == false)
            dialog?.show()

    }


}