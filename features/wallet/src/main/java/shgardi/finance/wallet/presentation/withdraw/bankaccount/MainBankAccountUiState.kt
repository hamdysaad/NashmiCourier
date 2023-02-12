package shgardi.finance.wallet.presentation.withdraw.bankaccount

import android.content.Context
import androidx.databinding.ViewDataBinding
import shgardi.finance.wallet.domain.models.BankAccountModel

interface MainBankAccountUiState {
    fun getLayoutRes(): Int
    fun bind(
        item: ViewDataBinding?,
        position: Int,
        context: Context,
        bankAccountsListeners: BankingAccountListeners
    )

    fun getId(): String
    fun state(): BankAccountModel?
}