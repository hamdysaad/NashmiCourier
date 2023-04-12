package shgardi.finance.wallet.presentation.withdraw.stc.ui_state

import android.content.Context
import androidx.databinding.Bindable
import androidx.databinding.ObservableField
import com.shgardi.auth.AuthenticationValidator
import com.shgardi.basecore.pref.COUNTRY_CODE_SAUDI
import com.shgardi.basecore.presentation.bases.BaseUiState
import com.shgardi.basecore.presentation.utils.to2DigitDouble
import shgardi.finance.wallet.R
import shgardi.finance.wallet.BR

class WithDrawStcUiState(val context: Context) : BaseUiState() {

    @Bindable
    var walletValue: Double = 0.0 // value from intent
        set(value) {
            notifyPropertyChanged(BR.walletValue)
            field = value
        }

    var transactionValue: Double = 0.0
    var minTransaction: Double = 0.0
    var maxTransaction: Double = 0.0
    var commission: Double = 0.0
    var commissionValue: Double = 0.0
    val transactionValueError = ObservableField<String>()


    //=======Phone number variables==============
    var phoneNumber: String? = null
    var confirmPhoneNumber: String? = null
    val phoneNumberFormat = ObservableField<String>()
    val confirmNumberChanged = ObservableField<String>()

    @Bindable
    var enabledSubmit: Boolean = false
        set(value) {
            notifyPropertyChanged(BR.enabledSubmit)
            field = value
        }

    //==========================
    @Bindable
    var transactionsAmountFees: String = ""
        set(value) {
            notifyPropertyChanged(BR.transactionsAmountFees)
            field = value
        }

    fun setupUiState(
        walletValue: Double,
        commission: Double,
        minTransaction: Double,
        maxTransaction: Double
    ) {
        this.walletValue = walletValue
        this.commission = commission
        this.minTransaction = minTransaction
        this.maxTransaction = maxTransaction

        setUpAmountFees()
    }

    fun onAmountTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
        val amount = if (s.toString().isNotEmpty()) s.toString().toDouble() else 0.0
        transactionValue = amount // for setting amount to field that go on API

        if (amount != 0.0) // calculate amount fees
            calculateFees(amount)
        else
            setUpAmountFees() // reset fees if amount ==0.0

        updateEnableSubmit()
    }

    private fun calculateFees(amount: Double) {
        checkTransactionValue(amount)

        val x = amount.times(commission).div(100)
        transactionsAmountFees =
            "(".plus(
                String.format(
                    context.getString(R.string.the_transaction_fee_amount_is_1_15),
                    x.to2DigitDouble()
                ).plus(" ${context.getString(R.string.currency_unit)} )")
            )
        commissionValue = x
    }

    private fun checkTransactionValue(amount: Double) {
        if (amount !in minTransaction..maxTransaction)
            transactionValueError.set(
                String.format(
                    context.getString(R.string.max_transaction_value),
                    minTransaction.toString(),
                    maxTransaction.toString()
                )
            )
        else
            transactionValueError.set(null)

    }

    fun setUpAmountHint(): String {
        return String.format(
            context.getString(R.string.max_transaction_value),
            minTransaction,
            maxTransaction,
        )
    }

    private fun setUpAmountFees() {
        transactionsAmountFees = "(".plus(
            String.format(
                context.getString(R.string.withdrawal_fee), commission.toString()
            ).plus(" % )")
        )
    }

    //=========== start phone number operations =================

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
        if (AuthenticationValidator.validatePhoneNumber(
                COUNTRY_CODE_SAUDI,
                phone
            ).first.isNotValid()
        ) {
            if (type == "phone")
                phoneNumberFormat.set(context.getString(R.string.please_enter_a_valid_phone_number))
            else
                confirmNumberChanged.set(context.getString(R.string.please_enter_a_valid_phone_number))

        } else {
            if (type == "phone")
                phoneNumberFormat.set(null)

            if (phoneNumber == confirmPhoneNumber)
                confirmNumberChanged.set(null)
            else
                confirmNumberChanged.set(context.getString(R.string.phone_number_not_match))
        }
        updateEnableSubmit()
    }

    private fun updateEnableSubmit() {
        enabledSubmit =
            phoneNumberFormat.get() == null && confirmNumberChanged.get() == null && !phoneNumber.isNullOrEmpty() && !confirmPhoneNumber.isNullOrEmpty()
                    && walletValue != 0.0 && transactionValue != 0.0 && transactionValue <= walletValue && transactionValue in minTransaction..maxTransaction
    }

}