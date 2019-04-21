package com.mnasat.nashmi.courier.data

import com.google.gson.annotations.SerializedName
import java.io.Serializable
class OrderState() : Serializable {

    @SerializedName("order")
    var order: Order = Order()

    @SerializedName("driver")
    var driver: Driver = Driver()


    inner class Order : Serializable {

        @SerializedName("id")
        var id: String = ""

        @SerializedName("details")
        var details: String = ""

        @SerializedName("pickupLocation")
        var pickupLocation: Location = Location()

        @SerializedName("pickupLocationDetails")
        var pickupLocationDetails: String = ""

        @SerializedName("pickupGeoLocation")
        var pickupGeoLocation: String = ""

        @SerializedName("dropOffLocation")
        var dropOffLocation: Location = Location()

        @SerializedName("dropOffLocationDetails")
        var dropOffLocationDetails: String = ""

        @SerializedName("dropOffGeoLocation")
        var dropOffGeoLocation: String = ""

        @SerializedName("imageBase64String")
        var imageBase64String: String = ""

        @SerializedName("imageUrl")
        var imageUrl: String = ""

        @SerializedName("promoCode")
        var promoCode: String = ""

        @SerializedName("orderStatus")
        var orderStatus: Int = 0

    }

    inner class Driver : Serializable {

        @SerializedName("id")
        var id: String = ""

        @SerializedName("name")
        var name: String = ""

        @SerializedName("phoneNumber")
        var phoneNumber: String = ""

        @SerializedName("profilePictureUrl")
        var profilePictureUrl: String = ""

        @SerializedName("rating")
        var rating: Int = 0

        @SerializedName("isBusy")
        var isBusy: Boolean = true

        @SerializedName("status")
        var status: Int = 0


    }

    inner class Location : Serializable {
        @SerializedName("latitude")
        var latitude: Double = 0.0

        @SerializedName("longitude")
        var longitude: Double = 0.0
    }
}