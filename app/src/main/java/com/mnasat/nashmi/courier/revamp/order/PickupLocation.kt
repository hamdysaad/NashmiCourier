package com.mnasat.nashmi.courier.revamp.order

import android.os.Parcelable
import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import kotlinx.android.parcel.Parcelize
import java.io.Serializable


@Parcelize
class PickupLocation(
        @SerializedName(alternate = arrayOf("Latitude"), value = "latitude")
        var latitude: Double? = null,

        @SerializedName(alternate = arrayOf("Longitude"), value = "longitude")
        var longitude: Double? = null
) : Parcelable