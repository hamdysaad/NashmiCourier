package com.mnasat.nashmi.courier.presentation.finance.bankaccountlist.uiState

import android.content.Context
import android.view.View
import androidx.databinding.ViewDataBinding
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.finance.bank_accounts.entity.BankAccountModel
import com.mnasat.nashmi.courier.presentation.finance.bankaccountlist.listener.BankAccountsListeners
import com.mnasat.nashmi.courier.presentation.finance.bankaccountlist.listener.BankingAccountListeners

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