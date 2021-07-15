package com.mnasat.nashmi.courier.domain.models.responses

import android.os.Parcelable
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
    var number: String? = ""
): Parcelable