package base.shgardi.basestructure.presentation.base_donation.donate.donate_ui_state

import android.widget.RadioButton
import android.widget.RadioGroup
import androidx.databinding.ObservableBoolean
import androidx.databinding.ObservableField
import base.shgardi.basestructure.R
import base.shgardi.basestructure.app_base.common.OrderPaymentType
import base.shgardi.basestructure.online_payment.HyperPayMethodType
import base.shgardi.basestructure.presentation.base_donation.ui_state.DonationPartnerUiState
import base.shgardi.basestructure.presentation.base_donation.donate.event_listener.DonateListener

class DonateUiState(private val donateListener: DonateListener) {
    var walletValue: Double = 0.0
    var enabledSubmit = ObservableBoolean(false)
    var donateValue = 0.0
    var hyperPayMethodType: Int? = HyperPayMethodType.VisaMaster.value
    var paymentType = ObservableField(OrderPaymentType.UNDEFINED)
    var partnerUiState = DonationPartnerUiState()

    fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
        if (s.isNotEmpty()) {
            if (paymentType.get() != OrderPaymentType.UNDEFINED)
                enabledSubmit.set(true)
            donateListener.clearRBFocus()
            donateValue = s.toString().toDouble()
        }
    }

    fun choosePaymentType(paymentType: Int) {
        this.paymentType.set(paymentType)
        if (donateValue > 0)
            enabledSubmit.set(true)
    }


    fun onCheckChanged(radioGroup: RadioGroup, checkedId: Int) {

        if (radioGroup.findViewById<RadioButton>(checkedId)?.isChecked == false) return

        if (checkedId > -1) {
            when (checkedId) {
                R.id.rb_5 -> donateValue = 5.0
                R.id.rb_10 -> donateValue = 10.0
                R.id.rb_30 -> donateValue = 30.0
                R.id.rb_50 -> donateValue = 50.0
                else -> {
                    return
                }
            }
            if (paymentType.get() != OrderPaymentType.UNDEFINED)
                enabledSubmit.set(true)
            donateListener.clearETFocus()

        }
    }

    fun checkDonate() {

        val minAmount = partnerUiState.minAmount ?: 5
        val maxAmount = partnerUiState.maxAmount ?: 2000
        if (donateValue.toInt() in minAmount..maxAmount) {
            if (donateValue > walletValue && paymentType.get() == OrderPaymentType.N_WALLET)
                donateListener.navigateToWalletCharge()
            else
                donateListener.donate(true)
        } else
            donateListener.notValidAmount()
    }
}