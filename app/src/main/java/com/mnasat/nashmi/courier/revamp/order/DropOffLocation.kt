package com.mnasat.nashmi.courier.revamp.order

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

class DropOffLocation : Serializable {

    @SerializedName(alternate = arrayOf("Latitude"), value = "latitude")
    var latitude: Double? = null

    @SerializedName(alternate = arrayOf("Longitude"), value = "longitude")
    var longitude: Double? = null
}