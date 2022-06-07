package com.mnasat.nashmi.courier.presentation.finance.bankaccountlist.listener

import com.mnasat.nashmi.courier.domain.finance.bank_accounts.entity.BankAccountModel

interface SelectBankAccountListeners : BankingAccountListeners {
    fun observePrimary(primaryBankItem: BankAccountModel)
    fun openWithDraw()
}