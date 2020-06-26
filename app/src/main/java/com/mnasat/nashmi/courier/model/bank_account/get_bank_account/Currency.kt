package com.mnasat.nashmi.courier.model.bank_account.get_bank_account

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
class Currency(
    var id: String = "",
    var isActivee: Boolean = false,
    var name: String = ""
): Parcelable