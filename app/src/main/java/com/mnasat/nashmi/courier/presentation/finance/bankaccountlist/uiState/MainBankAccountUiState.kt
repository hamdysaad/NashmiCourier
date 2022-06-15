package com.mnasat.nashmi.courier.presentation.finance.bankaccountlist.uiState

import android.content.Context
import android.view.View
import com.mnasat.nashmi.courier.domain.finance.bank_accounts.entity.BankAccountModel
import com.mnasat.nashmi.courier.presentation.finance.bankaccountlist.listener.BankingAccountListeners

interface MainBankAccountUiState {
    fun getLayoutRes(): Int
    fun bind(
        item: View?,
        position: Int,
        context: Context,
        bankAccountsListeners: BankingAccountListeners
    )

    fun getId(): String
    fun state(): BankAccountModel?
}