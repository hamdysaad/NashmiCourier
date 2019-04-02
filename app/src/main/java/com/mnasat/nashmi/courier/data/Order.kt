package com.mnasat.nashmi.courier.data

import com.google.gson.annotations.SerializedName
import java.io.Serializable

class Order : Serializable {

    @SerializedName("id")
    var id: String = ""

    @SerializedName("details")
    var details: String = ""

    @SerializedName("imageBase64String")
    var imageBase64String: String = ""

    @SerializedName("promoCode")
    var promoCode: String = ""

    @SerializedName("pickupLocation")
    var pickupLocation: NashmiLocation = NashmiLocation()

    @SerializedName("dropOffLocation")
    var dropOffLocation: NashmiLocation = NashmiLocation()

    inner class NashmiLocation : Serializable {
        @SerializedName("latitude")
        var latitude: Double = 0.0

        @SerializedName("longitude")
        var longitude: Double = 0.0

        @SerializedName("address")
        var address: String = ""

        @SerializedName("address_details")
        var address_details: String = ""

    }

    companion object {
        const val SUMiTTED = 1
        const val ASSIGNING_DRIVER = 2
        const val DriverAssigned = 3
        const val Pickingup = 4
        const val Delivering = 5
        const val Delivered = 6
    }
}