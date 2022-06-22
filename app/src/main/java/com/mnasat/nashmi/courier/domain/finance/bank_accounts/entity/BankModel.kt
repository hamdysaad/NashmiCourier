package com.mnasat.nashmi.courier.domain.finance.bank_accounts.entity

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize

class BankModel(
    var id: String? = "",
    var name: String? = ""
) : Parcelable