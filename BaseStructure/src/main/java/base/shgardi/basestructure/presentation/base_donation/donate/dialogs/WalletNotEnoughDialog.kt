package base.shgardi.basestructure.presentation.base_donation.donate.dialogs

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.setFragmentResult
import androidx.navigation.fragment.navArgs
import base.shgardi.basestructure.R
import base.shgardi.basestructure.databinding.DialogPaymentBalanceBinding
import com.google.android.material.bottomsheet.BottomSheetDialogFragment


class WalletNotEnoughDialog : BottomSheetDialogFragment() {
    lateinit var binding: DialogPaymentBalanceBinding
    private val dialogPaymentBalanceArgs: WalletNotEnoughDialogArgs by navArgs()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(DialogFragment.STYLE_NORMAL, R.style.bottomSheetNoDrag)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.setCanceledOnTouchOutside(true)

        val window = dialog?.window
        window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )
        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        binding =
            DataBindingUtil.inflate(inflater, R.layout.dialog_payment_balance, container, false)
        settingValue()
        return binding.root

    }

    private fun settingValue() {
        binding.walletValue.text = dialogPaymentBalanceArgs.walletValue
        binding.finalTotal.text = dialogPaymentBalanceArgs.donateValue.plus(" ")
            .plus(context?.getString(R.string.currency_unit))

        binding.topup.setOnClickListener {
            dialog?.dismiss()
            setResultListener("onTopUp","onTopUp")
        }

        binding.ivClose.setOnClickListener {
            dialog?.dismiss()
        }

        binding.back.apply {
            visibility = dialogPaymentBalanceArgs.changePaymentVisibility
            setOnClickListener {
                dialog?.dismiss()
                setResultListener("back","back")
            }
        }
    }

    private fun setResultListener(key: String, value: String) {
        val bundle = Bundle()
        bundle.putString(key, value)
        setFragmentResult("Result", bundle)

    }

}