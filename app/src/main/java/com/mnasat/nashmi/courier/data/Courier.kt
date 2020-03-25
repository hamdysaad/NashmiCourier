package com.mnasat.nashmi.courier.data

import com.google.gson.annotations.SerializedName
import java.io.Serializable

class Courier() : Serializable {

    @SerializedName("id")
    var id: String

    @SerializedName("name")
    var name: String

    @SerializedName("phoneNumber")
    var phoneNumber: String

    @SerializedName("assignedOrder")
    var assignedOrder: Order

    @SerializedName("profilePictureUrl")
    var profilePictureUrl: String

    @SerializedName("rating")
    var rating: Double

    @SerializedName("isBusy")
    var isBusy: Boolean

    init {
        id = ""
        name = ""
        phoneNumber = ""
        assignedOrder = Order()
        profilePictureUrl = ""
        rating = 0.0
        isBusy = false
    }
}
