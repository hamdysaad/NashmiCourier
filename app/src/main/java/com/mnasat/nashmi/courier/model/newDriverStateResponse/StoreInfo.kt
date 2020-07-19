package com.mnasat.nashmi.courier.model.newDriverStateResponse

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
class StoreInfo(
    var fullName: String? = "",
    var id: String? = "",
    var phoneNumber: String? = "",
    var profilePictureUrl: String? = "",
    var rate: Double? = 0.0
): Parcelable