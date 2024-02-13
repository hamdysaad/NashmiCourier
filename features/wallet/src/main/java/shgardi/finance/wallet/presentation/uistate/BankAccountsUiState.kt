package shgardi.finance.wallet.presentation.uistate

import android.content.Context
import android.view.View
import androidx.databinding.ViewDataBinding
import com.shgardi.basecore.data.utils.images.imageBankUrl
import shgardi.finance.wallet.R
import shgardi.finance.wallet.databinding.ItemBankAccountsBinding
import shgardi.finance.wallet.presentation.listeners.BankAccountsListeners
import shgardi.finance.wallet.domain.models.BankAccountModel
import shgardi.finance.wallet.presentation.withdraw.bankaccount.BankingAccountListeners
import shgardi.finance.wallet.presentation.withdraw.bankaccount.MainBankAccountUiState

class BankAccountsUiState(val item: BankAccountModel) : MainBankAccountUiState {
    override fun getLayoutRes(): Int = R.layout.item_bank_accounts
    lateinit var bankAccountsListeners: BankAccountsListeners

    override fun bind(
        item: ViewDataBinding?,
        position: Int,
        context: Context,
        bankAccountsListeners: BankingAccountListeners
    ) {
        if (item is ItemBankAccountsBinding) {
            val binding = item
            binding.uiState = this
            if (bankAccountsListeners is BankAccountsListeners) this.bankAccountsListeners =
                bankAccountsListeners
        }
    }

    override fun getId(): String = item.id
    override fun state(): BankAccountModel = item
    fun primaryVisibility(): Int = if (item.isPrimary.get() == true) View.VISIBLE else View.INVISIBLE
    fun deleteVisibility(): Int = if (item.isPrimary.get() ==true) View.INVISIBLE else View.VISIBLE
    fun updateBankLogo(): String {
        return imageBankUrl.plus(item.bankLogoUrl)
    }

    fun accountNum(context: Context): String =
        context.getString(R.string.account_no).plus(" ").plus("......")
            .plus(item.number?.takeLast(4))

    fun selectPrimaryAccount() {
        bankAccountsListeners.setBankAccountPrimary(item)
    }

    fun deleteBankAccount() {
        bankAccountsListeners.deleteBankAccount(item.id)
    }
}