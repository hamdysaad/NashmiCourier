package shgardi.finance.wallet.presentation.listeners

import shgardi.finance.wallet.presentation.withdraw.BankAccountModel
import shgardi.finance.wallet.presentation.withdraw.BankingAccountListeners

interface BankAccountsListeners : BankingAccountListeners {
    fun addNewBankAccount()
    fun deleteBankAccount(bankId: String)
    fun setBankAccountPrimary(primaryBankItem: BankAccountModel)
}