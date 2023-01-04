package shgardi.finance.wallet.domain.models

import android.content.Context
import androidx.databinding.ViewDataBinding
import shgardi.finance.wallet.R
import shgardi.finance.wallet.presentation.withdraw.BankAccountModel
import shgardi.finance.wallet.presentation.withdraw.BankingAccountListeners
import shgardi.finance.wallet.presentation.withdraw.MainBankAccountUiState

class EmptyBankAccounts : MainBankAccountUiState {
    override fun getLayoutRes(): Int = R.layout.empty_bank_accounts

    override
    fun bind(
        item: ViewDataBinding?,
        position: Int,
        context: Context,
        bankAccountsListeners: BankingAccountListeners
    ) {}

    override fun getId(): String = ""
    override fun state(): BankAccountModel? = null
}