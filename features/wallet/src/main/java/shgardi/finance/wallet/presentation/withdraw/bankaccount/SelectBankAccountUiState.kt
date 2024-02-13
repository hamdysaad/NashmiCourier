package shgardi.finance.wallet.presentation.withdraw.bankaccount

import android.content.Context
import androidx.databinding.ViewDataBinding
import com.shgardi.basecore.data.utils.images.imageBankUrl
import shgardi.finance.wallet.R
import shgardi.finance.wallet.databinding.WithdrawItemSelectBankAccountBinding
import shgardi.finance.wallet.domain.models.BankAccountModel


class SelectBankAccountUiState(val item: BankAccountModel) : MainBankAccountUiState {
    var position: Int = 0
    lateinit var bankingAccountListeners: SelectBankAccountListeners
    override fun getLayoutRes(): Int = R.layout.withdraw_item_select_bank_account

    override
    fun bind(
        item: ViewDataBinding?,
        position: Int,
        context: Context,
        bankAccountsListeners: BankingAccountListeners
    ) {

        if (item is WithdrawItemSelectBankAccountBinding) {
            val binding = item
            this.position = position
            binding.uiState = this
            this.bankingAccountListeners = bankAccountsListeners as SelectBankAccountListeners
            // observe primary account
            if (this.item.isPrimary.get() == true) {
                bankAccountsListeners.observePrimary(this.item, position)
            }
        }
    }

    override fun getId(): String = item.id
    override fun state(): BankAccountModel = item

    fun selectPrimaryAccount() {
        if (item.isPrimary.get() == true) {
            return
        }
        item.isPrimary.set(true)
        bankingAccountListeners.observePrimary(this.item, position)
        bankingAccountListeners.setBankAccountPrimary(this, position)
    }

    fun updateBankLogo(): String {
        return imageBankUrl.plus(item.bankLogoUrl)
    }

    fun accountNum(context: Context): String =
        context.getString(R.string.account_no).plus(" ").plus("......")
            .plus(item.number?.takeLast(4))

}