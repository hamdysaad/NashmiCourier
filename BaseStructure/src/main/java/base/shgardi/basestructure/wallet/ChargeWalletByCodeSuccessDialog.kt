package base.shgardi.basestructure.wallet

import android.content.Context
import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.Window
import base.shgardi.basestructure.R
import base.shgardi.basestructure.databinding.WalletCodeChargeSuccessDialogBinding
import com.google.android.material.bottomsheet.BottomSheetDialog


class ChargeWalletByCodeSuccessDialog {

    private var binding: WalletCodeChargeSuccessDialogBinding? = null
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

        binding = WalletCodeChargeSuccessDialogBinding.inflate(LayoutInflater.from(context))
        val binding = binding ?: return
        dialog?.setContentView(binding.root)


        val window = dialog?.window
        window?.setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        )
        window?.setGravity(Gravity.BOTTOM)
        //  window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        //  window?.setWindowAnimations(base.shgardi.basestructure.R.style.DialogAnimationSlideUp)

        binding.chargeAmount.text = chargeValue.toString().plus(context.getString(R.string.sar))

        binding.dismiss.setOnClickListener {
            dialog?.dismiss()
            callback?.invoke()
        }

        if (dialog?.isShowing == false)
            dialog?.show()

    }


}