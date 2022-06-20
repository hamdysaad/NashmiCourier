package com.mnasat.nashmi.courier.data.finance.bank_accounts.dto

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
class Bank(
    var id: String? = "",
    var name: String? = ""
):Parcelable