package shgardi.finance.wallet.domain.models

import androidx.databinding.ObservableField
import shgardi.finance.wallet.data.dto.UserClaimModel
import shgardi.lib.wallet.domain.entity.responses.UserClaimResponse

fun mapBankAccountsResult(result: List<BankItem>?): List<BankAccountModel> {
    val bankAccountModel: MutableList<BankAccountModel> = mutableListOf()
    result?.map { bankAccountDto ->
        bankAccountModel.add(bankAccountDto.mapToBankAccountModel())
    }
    return bankAccountModel
}

fun BankItem.mapToBankAccountModel() = BankAccountModel(
        bank = BankModel(this.bank?.id, this.bank?.name),
        bankId = this.bankId ?: "",
        bankName = this.bankName,
        currency = this.currency,
        currencyId = this.currencyId,
        currencyName = this.currencyName,
        iban = this.iban,
        id = this.id ?: "",
        isActive = this.isActive,
        isPrimary = ObservableField(this.isPrimary),
        name = this.name,
        number = this.number,
        bankLogoUrl = this.bankLogoUrl,
        commissionApplied = this.commissionApplied
)

fun PrimaryAccountMainData.mapToBankAccountModel() = BankAccountModel(
        bankId = this.bankId ?: "",
        bankName = this.bankName,
        iban = this.iban,
        id = this.id ?: "",
        isActive = this.isActive,
        isPrimary = ObservableField(this.isPrimary),
        name = this.name,
        number = this.number,
)


fun UserClaimResponse.mapToClaimResponse() = UserClaimModel(
        status = this.status,
        title = this.title,
        traceId = this.traceId,
        type = this.type
)
