package com.mnasat.nashmi.courier.presentation.models

import android.os.Parcelable
import com.google.android.gms.maps.model.LatLng
import com.google.gson.annotations.SerializedName
import kotlinx.android.parcel.Parcelize

@Parcelize
data class DropOffLocation(
    @SerializedName(alternate = arrayOf("Latitude"), value = "latitude")
    var latitude: Double? = null,
    @SerializedName(alternate = arrayOf("Longitude"), value = "longitude")
    var longitude: Double? = null
) : Parcelable{


}