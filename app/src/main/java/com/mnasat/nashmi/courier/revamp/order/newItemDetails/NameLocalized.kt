package com.mnasat.nashmi.courier.revamp.order.newItemDetails

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
class NameLocalized(
    var ar: String? = "",
    var en: String? = ""
): Parcelable