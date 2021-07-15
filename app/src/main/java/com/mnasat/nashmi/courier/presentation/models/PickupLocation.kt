package com.mnasat.nashmi.courier.presentation.models

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.android.parcel.Parcelize

@Parcelize
class PickupLocation(
    @SerializedName(alternate = arrayOf("Latitude"), value = "latitude")
    var latitude: Double = 0.0,

    @SerializedName(alternate = arrayOf("Longitude"), value = "longitude")
    var longitude: Double = 0.0
) : Parcelable