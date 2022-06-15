package com.mnasat.nashmi.courier.domain.finance.bank_accounts.entity

import android.os.Parcelable
import com.mnasat.nashmi.courier.domain.models.responses.Currency
import com.mnasat.nashmi.courier.presentation.finance.bankaccountlist.uiState.MainBankAccountUiState
import kotlinx.android.parcel.Parcelize

@Parcelize
class BankAccountModel(
    var bank: BankModel? = BankModel(),
    var bankId: String = "",
    var bankName: String? = "",
    var currency: Currency? = Currency(),
    var currencyId: String? = "",
    var currencyName: String? = "",
    var iban: String? = "",
    var id: String = "",
    var isActive: Boolean? = false,
    var isPrimary: Boolean = false,
    var name: String? = "",
    var number: String? = "",
    var bankLogoUrl: String? = null,
) : Parcelable