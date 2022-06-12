package com.mnasat.nashmi.courier.presentation.finance.bankaccountlist.uiState

import android.content.Context
import android.util.Log
import android.view.View
import androidx.databinding.DataBindingUtil
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.databinding.ItemSelectBankAccountBinding
import com.mnasat.nashmi.courier.domain.finance.bank_accounts.entity.BankAccountModel
import com.mnasat.nashmi.courier.presentation.finance.bankaccountlist.listener.BankingAccountListeners
import com.mnasat.nashmi.courier.presentation.finance.bankaccountlist.listener.SelectBankAccountListeners

class SelectBankAccountUiState(val item: BankAccountModel) : MainBankAccountUiState {
    var position: Int = 0
    lateinit var bankingAccountListeners: SelectBankAccountListeners
    override fun getLayoutRes(): Int = R.layout.item_select_bank_account

    override
    fun bind(
        item: View?,
        position: Int,
        context: Context,
        bankAccountsListeners: BankingAccountListeners
    ) {
        item ?: return
        val binding = DataBindingUtil.bind<ItemSelectBankAccountBinding>(item)
        this.position = position
        binding?.uiState = this
        this.bankingAccountListeners = bankAccountsListeners as SelectBankAccountListeners
        // observe primary account
        if (this.item.isPrimary) {
            Log.e("SelectAccountsFragment", "bind: " + this.item.isPrimary + " " + position)
            bankAccountsListeners.observePrimary(this.item, position)
        }
    }

    override fun getId(): String = item.id
    override fun state(): BankAccountModel = item

    fun selectPrimaryAccount() {
        Log.e("selectPrimaryAccount", "bind: " + position)
        item.isPrimary = true
        bankingAccountListeners.setBankAccountPrimary(this, position)
    }

    fun updateBankLogo(): String {
        return item.bankLogoUrl.takeIf { it != null } ?: ""
    }

    fun accountNum(context: Context): String =
        context.getString(R.string.account_no).plus(" ").plus("......")
            .plus(item.number?.takeLast(4))

}