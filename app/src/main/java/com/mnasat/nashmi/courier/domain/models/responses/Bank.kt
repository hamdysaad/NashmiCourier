package com.mnasat.nashmi.courier.domain.models.responses

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
class Bank(
    var id: String? = "",
    var name: String? = ""
):Parcelable