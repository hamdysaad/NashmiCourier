package com.mnasat.nashmi.courier.model.bank_account.get_bank_account

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
class Item(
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