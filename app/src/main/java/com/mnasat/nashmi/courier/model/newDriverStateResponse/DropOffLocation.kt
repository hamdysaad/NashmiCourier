package com.mnasat.nashmi.courier.model.newDriverStateResponse

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
class DropOffLocation(
    var latitude: Double? = 0.0,
    var longitude: Double? = 0.0
): Parcelable