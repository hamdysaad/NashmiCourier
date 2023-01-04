package shgardi.finance.wallet.domain.models

import shgardi.finance.wallet.presentation.withdraw.BankAccountModel
import shgardi.finance.wallet.presentation.withdraw.BankModel

fun mapBankAccountsResult(result: List<BankItem>?): List<BankAccountModel> {
    val bankAccountModel: MutableList<BankAccountModel> = mutableListOf()
    result?.map { bankAccountDto ->
        bankAccountModel.add(bankAccountDto.mapToBankAccountModel())
    }
    return bankAccountModel
}

fun BankItem.mapToBankAccountModel() = BankAccountModel(
    bank = BankModel(this.bank?.id, this.bank?.name),
    bankId = this.bankId?:"",
    bankName = this.bankName,
    currency = this.currency,
    currencyId = this.currencyId,
    currencyName = this.currencyName,
    iban = this.iban,
    id = this.id ?: "",
    isActive = this.isActive,
    isPrimary = this.isPrimary ?: false,
    name = this.name,
    number = this.number,
    bankLogoUrl = this.bankLogoUrl
)

fun PrimaryAccountMainData.mapToBankAccountModel() = BankAccountModel(
    bankId = this.bankId?:"",
    bankName = this.bankName,
    iban = this.iban,
    id = this.id ?: "",
    isActive = this.isActive,
    isPrimary = this.isPrimary ?: false,
    name = this.name,
    number = this.number,
)

