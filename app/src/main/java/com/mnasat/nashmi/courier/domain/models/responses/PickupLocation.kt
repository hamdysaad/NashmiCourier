package com.mnasat.nashmi.courier.domain.models.responses

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.android.parcel.Parcelize

@Parcelize
class PickupLocation(
    var latitude: Double = 0.0,

    var longitude: Double = 0.0
) : Parcelable