package base.shgardi.basestructure.presentation.finance.moneytransfer.ui_state

import android.content.Context
import android.view.View
import androidx.databinding.Bindable
import androidx.databinding.ObservableField
import base.shgardi.basestructure.App
import base.shgardi.basestructure.BR
import base.shgardi.basestructure.R
import base.shgardi.basestructure.app_base.COUNTRY_CODE_EGYPT
import base.shgardi.basestructure.app_base.COUNTRY_CODE_SAUDI
import base.shgardi.basestructure.domain.finance.wallet.entity.TransferConfigModel
import base.shgardi.basestructure.presentation.BaseUiState
import base.shgardi.basestructure.presentation.authentication.AuthenticationValidator
import base.shgardi.basestructure.wallet.charge_wallet.ChargeWalletListener

class MoneyTransferUiState : BaseUiState() {

    private var walletAmount: Float = 0F
    var transferAmount: Float = 0.0F
    var transferFee: Float = 0F
    var minAmount: Float = 0F
    var maxAmount: Float = 0F
    lateinit var context: Context

    @Bindable
    var amountWarningVisibility: Int = View.GONE

    @Bindable
    var amountWarningText: String = ""

    @Bindable
    var amountWarningIcon: Int = R.drawable.ic_warning_circle

    @Bindable
    var amountWarningTextColor: Int = R.color.warning_color

    @Bindable
    var enabledSubmit: Boolean = false
    val phoneNumberFormat = ObservableField<String>()
    val confirmNumberChanged = ObservableField<String>()
    var phoneNumber: String? = null
    var userPhoneNumber: String? = null

    var confirmPhoneNumber: String? = null

    var inputPhonePrefix: String = COUNTRY_CODE_SAUDI

    lateinit var listener: ChargeWalletListener

    fun updateFromArguments(moneyTransferConfig: TransferConfigModel?) {
        walletAmount = moneyTransferConfig?.walletAmount ?: 0F
        minAmount = moneyTransferConfig?.minTransfer ?: 0F
        maxAmount = moneyTransferConfig?.maxTransfer ?: 0F
        transferFee = moneyTransferConfig?.transferFee ?: 0F
        updateCountryCodeVisibility()

    }

    private fun updateCountryCodeVisibility(): Int = if (App.appInstance?.getIsDebugBuild() == true) View.VISIBLE else View.GONE

    fun updateTransferFee(): String = context.getString(R.string.transfer_fee).plus("( ").plus(transferFee).plus(" % )")

    fun updateTransferAmountHint(): String = context.getString(R.string.transfer_amount_hint).plus(" ( $minAmount ${context.getString(R.string.sar)} ) ${context.getString(R.string.to_text)} ( $maxAmount  ${context.getString(R.string.sar)} ) ")

    fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
        if (s.isNotEmpty()) {
            listener.clearRBFocus(s.toString().toFloat())
            updateWarningText(s.toString().toFloat())
        } else {
            listener.clearRBFocus(0F)
        }
    }

    fun onTextNumberChanged(s: CharSequence, start: Int, before: Int, count: Int) {
        phoneNumber = s.toString()
        if (s.isNotEmpty()) {
            validateNumber(s.toString(), "phone")
        }
    }

    fun onTextConfirmNumberChanged(s: CharSequence, start: Int, before: Int, count: Int) {
        confirmPhoneNumber = s.toString()
        if (s.isNotEmpty()) {
            validateNumber(s.toString(), "confirm")
        }
    }

    private fun validateNumber(phone: String, type: String) {
        if (AuthenticationValidator.validatePhoneNumber(if (inputPhonePrefix == COUNTRY_CODE_SAUDI) COUNTRY_CODE_SAUDI else COUNTRY_CODE_EGYPT, phone).first.isNotValid()) {
            if (type == "phone")
                phoneNumberFormat.set(context.getString(R.string.please_enter_a_valid_phone_number))
            else
                confirmNumberChanged.set(context.getString(R.string.please_enter_a_valid_phone_number))

        } else {
            if (inputPhonePrefix.plus(phoneNumber) == userPhoneNumber)
                phoneNumberFormat.set(context.getString(R.string.cant_transfer_number))
            else
                phoneNumberFormat.set(null)

            if (phoneNumber == confirmPhoneNumber)
                confirmNumberChanged.set(null)
            else
                confirmNumberChanged.set(context.getString(R.string.phone_number_not_match))
        }
        updateEnableSubmit()
    }

    fun updateWarningText(amount: Float) {
        // update amount after add fee
        val finalAmount = amount + (amount * transferFee / 100)

        if ((finalAmount > maxAmount) && (finalAmount < walletAmount)) {
            amountWarningText = context.getString(R.string.max_transfer_warning).plus(" ( ").plus(maxAmount).plus(" ").plus(context.getString(R.string.sar)).plus(" )")
            updateWarningAmountVisibility(View.VISIBLE)
            updateWarningIconAndColor(R.color.warning_color, R.drawable.ic_warning_circle)
        } else if (finalAmount < minAmount) {
            amountWarningText = context.getString(R.string.min_transfer_warning).plus(" ( ").plus(minAmount).plus(" ").plus(context.getString(R.string.sar)).plus(" )")
            updateWarningAmountVisibility(View.VISIBLE)
            updateWarningIconAndColor(R.color.warning_color, R.drawable.ic_warning_circle)
        } else if (finalAmount <= walletAmount) {
            updateWarningAmountVisibility(View.GONE)
        } else if (finalAmount > walletAmount) {
            updateWarningAmountVisibility(View.VISIBLE)
            amountWarningText = context.getString(R.string.outbound_transfer_warning)
            updateWarningIconAndColor(R.color.red_new2, R.drawable.ic_warning_amount)
        }

        transferAmount = amount
        updateEnableSubmit()
        notifyPropertyChanged(BR.amountWarningText)
    }

    private fun updateWarningIconAndColor(warningColor: Int, warningIcon: Int) {
        amountWarningIcon = warningIcon
        amountWarningTextColor = warningColor
        notifyPropertyChanged(BR.amountWarningTextColor)
        notifyPropertyChanged(BR.amountWarningIcon)
    }

    private fun updateWarningAmountVisibility(visibility: Int) {
        amountWarningVisibility = visibility
        notifyPropertyChanged(BR.amountWarningVisibility)
    }

    fun getWalletAmount(context: Context): String = walletAmount.toString().plus(" ").plus(context.getString(R.string.sar))

    // && transferAmount <= walletAmount
    private fun updateEnableSubmit() {
        val finalAmount = transferAmount + (transferAmount * transferFee / 100)
        enabledSubmit = phoneNumberFormat.get() == null && confirmNumberChanged.get() == null && !phoneNumber.isNullOrEmpty() && !confirmPhoneNumber.isNullOrEmpty() && inputPhonePrefix.plus(phoneNumber) != userPhoneNumber && walletAmount != 0F && transferAmount != 0F && finalAmount <= walletAmount && transferAmount in minAmount..maxAmount
        notifyPropertyChanged(BR.enabledSubmit)
    }

}