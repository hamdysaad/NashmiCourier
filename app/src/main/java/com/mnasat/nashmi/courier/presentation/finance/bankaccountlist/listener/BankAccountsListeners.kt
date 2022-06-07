package com.mnasat.nashmi.courier.presentation.finance.bankaccountlist.listener

interface BankAccountsListeners : BankingAccountListeners {
    fun addNewBankAccount()
    fun deleteBankAccount(bankId: String)
}