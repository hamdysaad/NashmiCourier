package shgardi.finance.wallet.presentation.listeners

import shgardi.finance.wallet.domain.models.BankAccountModel
import shgardi.finance.wallet.presentation.withdraw.bankaccount.BankingAccountListeners

interface BankAccountsListeners : BankingAccountListeners {
    fun addNewBankAccount()
    fun deleteBankAccount(bankId: String)
    fun setBankAccountPrimary(primaryBankItem: BankAccountModel)
}