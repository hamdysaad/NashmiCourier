package shgardi.finance.wallet.presentation.withdraw

import android.content.Context
import androidx.databinding.ViewDataBinding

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