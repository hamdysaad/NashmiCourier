package com.mnasat.nashmi.courier.data.finance.bank_accounts.dto

import android.os.Parcelable
import com.mnasat.nashmi.courier.domain.models.responses.Currency
import kotlinx.android.parcel.Parcelize

@Parcelize
class BankItem(
    var bank: Bank? = Bank(),
    var bankId: String? = "",
    var bankName: String? = "",
    var currency: Currency? = Currency(),
    var currencyId: String? = "",
    var currencyName: String? = "",
    var iban: String? = "",
    var id: String? = "",
    var isActive: Boolean? = false,
    var isPrimary: Boolean? = false,
    var name: String? = "",
    var number: String? = "",
    var bankLogoUrl: String? =null
): Parcelable