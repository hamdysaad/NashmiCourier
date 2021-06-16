package com.mnasat.nashmi.courier.domain.models.responses

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

class DriverOrderResponse : Serializable {
    @SerializedName("order")
    @Expose
    var driverStatuesOrder: DriverStatuesOrder? = null

    @SerializedName("user")
    @Expose
    var user: User? = null

    @SerializedName("storeInfo")
    @Expose
    var store: Store? = null

    @SerializedName("distance")
    @Expose
    var distance: Double? = null

    @SerializedName("price")
    @Expose
    var price: Double? = null

    @SerializedName("deliveryFee")
    @Expose
    val deliveryFee: Double? = null

    @SerializedName("orderNumber")
    @Expose
    var orderNumber: String? = null

    @SerializedName("notes")
    @Expose
    val notes: String? = null
    var stepNumber = 0
    var isDisableCancelOrder = false

    companion object {
        private const val serialVersionUID = -6406791333799998258L
    }
}