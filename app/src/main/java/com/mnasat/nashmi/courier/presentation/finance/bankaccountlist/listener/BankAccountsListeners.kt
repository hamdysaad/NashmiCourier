package com.mnasat.nashmi.courier.presentation.finance.bankaccountlist.listener

import com.mnasat.nashmi.courier.domain.finance.bank_accounts.entity.BankAccountModel

interface BankAccountsListeners : BankingAccountListeners {
    fun addNewBankAccount()
    fun deleteBankAccount(bankId: String)
    fun setBankAccountPrimary(primaryBankItem: BankAccountModel)
}