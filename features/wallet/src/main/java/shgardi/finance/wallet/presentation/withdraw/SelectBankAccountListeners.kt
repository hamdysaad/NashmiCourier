package shgardi.finance.wallet.presentation.withdraw

interface SelectBankAccountListeners : BankingAccountListeners {
    fun observePrimary(primaryBankItem: BankAccountModel,selectedPosition: Int)
    fun openWithDraw()
    fun addNewBankAccount()
    fun setBankAccountPrimary(primaryBankItem: SelectBankAccountUiState, selectedPosition: Int = 0)
}