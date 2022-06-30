package com.mnasat.nashmi.courier.presentation.finance.bankaccountlist.listener

import com.mnasat.nashmi.courier.domain.finance.bank_accounts.entity.BankAccountModel
import com.mnasat.nashmi.courier.presentation.finance.bankaccountlist.uiState.SelectBankAccountUiState

interface SelectBankAccountListeners : BankingAccountListeners {
    fun observePrimary(primaryBankItem: BankAccountModel,selectedPosition: Int)
    fun openWithDraw()
    fun addNewBankAccount()
    fun setBankAccountPrimary(primaryBankItem: SelectBankAccountUiState, selectedPosition: Int = 0)
}