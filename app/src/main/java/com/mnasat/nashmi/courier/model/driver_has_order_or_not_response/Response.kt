package com.mnasat.nashmi.courier.model.driver_has_order_or_not_response

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

class Response : Serializable {
    @SerializedName("order")
    @Expose
    var order: Order? = null

    @SerializedName("user")
    @Expose
    var user: User? = null

    @SerializedName("store")
    @Expose
    var store: Store? = null

    @SerializedName("items")
    @Expose
    var items: List<Item>? = null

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

    @SerializedName("IsDelivered")
    @Expose
    val isDelivered = false

    @SerializedName("IsPaid")
    @Expose
    val isPaid = false

    @SerializedName("PaymentType")
    @Expose
    val paymentType: String? = null
    var stepNumber = 0
    var isDisableCancelOrder = false

    companion object {
        const val serialVersionUID = -6406791333799998258L
    }
}