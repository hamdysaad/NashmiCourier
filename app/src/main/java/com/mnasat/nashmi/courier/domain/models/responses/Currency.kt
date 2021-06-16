package com.mnasat.nashmi.courier.domain.models.responses

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class Currency(
    var id: String = "",
    var isActivee: Boolean = false,
    var name: String = ""
): Parcelable