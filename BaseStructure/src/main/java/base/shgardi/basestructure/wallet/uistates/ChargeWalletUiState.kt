package base.shgardi.basestructure.wallet.uistates

import android.content.Context
import android.widget.RadioButton
import android.widget.RadioGroup
import androidx.databinding.Bindable
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import base.shgardi.basestructure.BR
import base.shgardi.basestructure.R
import base.shgardi.basestructure.app_base.common.OrderPaymentType
import base.shgardi.basestructure.online_payment.HyperPayMethodType
import base.shgardi.basestructure.presentation.BaseUiState
import base.shgardi.basestructure.wallet.charge_wallet.ChargeWalletListener

class ChargeWalletUiState() : BaseUiState() {
    @Bindable
    var requiredValueToCharged: Float = 0f
    var enabledSubmit = ObservableBoolean(false)
    var hyperPayMethodType: Int? = HyperPayMethodType.VisaMaster.value
    var paymentType = ObservableField(OrderPaymentType.UNDEFINED)

    @Bindable
    var submitBtnText: String = ""

    @Bindable
    var submitBtnEnabled: Boolean = false

    var minAmountToCharge: Float = 0f
    var maxAmountToCharge: Float = 0f
    lateinit var listener: ChargeWalletListener

    fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
        if (s.isNotEmpty()) {
            if (paymentType.get() != OrderPaymentType.UNDEFINED)
                enabledSubmit.set(true)
            listener.clearRBFocus(s.toString().toFloat())
        } else {
            listener.clearRBFocus(0F)
        }
    }

    fun choosePaymentType(paymentType: Int) {
        this.paymentType.set(paymentType)
        if (requiredValueToCharged > 0)
            enabledSubmit.set(true)
    }


    fun onCheckChanged(radioGroup: RadioGroup, checkedId: Int) {

        if (radioGroup.findViewById<RadioButton>(checkedId)?.isChecked == false) return
        if (checkedId > -1) {
            requiredValueToCharged = when (checkedId) {
                R.id._amount_50 -> 50f
                R.id._amount_100 -> 100f
                R.id._amount_200 -> 200f
                else -> {
                    return
                }
            }
            if (paymentType.get() != OrderPaymentType.UNDEFINED)
                enabledSubmit.set(true)

            listener.clearETFocus()
        }
    }

    fun checkValidation(): Boolean {
        return requiredValueToCharged in minAmountToCharge..maxAmountToCharge && hyperPayMethodType != HyperPayMethodType.DEFAULT.value
    }

    fun updateRequiredValue(amount: Float, context: Context) {
        requiredValueToCharged = amount
        submitBtnText = if (amount != 0f) context.getString(R.string.charge).plus(" ").plus(amount).plus(" ")
            .plus(context.getString(R.string.sar)) else context.getString(R.string.charge)
        notifyPropertyChanged(BR.requiredValueToCharged)
        notifyPropertyChanged(BR.submitBtnText)
        submitBtnEnabled = amount != 0f
        notifyPropertyChanged(BR.submitBtnEnabled)
    }
}