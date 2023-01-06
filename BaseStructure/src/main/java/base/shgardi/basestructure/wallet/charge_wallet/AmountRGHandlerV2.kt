package base.shgardi.basestructure.wallet.charge_wallet

import android.view.View
import android.widget.RadioButton
import android.widget.RadioGroup
import base.shgardi.basestructure.databinding.FragmentChargeWalletV2Binding
import base.shgardi.basestructure.wallet.WalletViewModel
import timber.log.Timber

class AmountRGHandlerV2(
    val walletActivityAbstract: AbstractChargeWalletActivityv2,
    val binding: FragmentChargeWalletV2Binding?,
    val vm: WalletViewModel
) {

    var isClearCheck: Boolean = false
    var amountRG = binding?.amountsRG

    init {
        amountRG?.let {
            it.setOnCheckedChangeListener { group, checkedId ->
                if (getRadioButton(checkedId)?.isChecked == true) {
                    Timber.e("checkedId $checkedId")
                    onAmountSelected(group, checkedId)
                }
            }
        }
    }

    private fun getRadioButton(checkedId: Int): RadioButton? {
        return amountRG?.let {
            it.findViewById(checkedId)
        }
    }

    private fun onAmountSelected(group: RadioGroup?, checkedId: Int) {
        walletActivityAbstract.hideKeyboard()
        val value = group?.findViewById<View>(checkedId)?.tag?.toString() ?: null
        Timber.e("tag = $value")
        walletActivityAbstract.amountEditTextHandler?.clearFocus()
        vm.requiredChargedAmount = value?.toFloat() ?: 0f
    }

    fun clearAmountSelection() {
        vm.requiredChargedAmount = 0f
        binding?.amountsRG?.let {
            it.post {
                it.clearCheck()
            }
        }
    }

}