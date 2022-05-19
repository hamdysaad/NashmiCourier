package com.mnasat.nashmi.courier.data.datasource.remote.orders.order_history

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import com.mnasat.nashmi.courier.presentation.utiles.Parser

class OrderHistoryApiModel {

    @SerializedName("id")
    @Expose
    var id: String? = null

    @SerializedName("orderStatus")
    @Expose
    var orderStatus: Int? = null

    @SerializedName("pickup_Details")
    @Expose
    var pickupDetails: String? = null

    @SerializedName("dropOff_Details")
    @Expose
    var dropOffDetails: String? = null

    @SerializedName("name")
    @Expose
    var name: String? = null

    @SerializedName("finalTotal")
    @Expose
    var finalTotal: Double? = null

    @SerializedName("orderType")
    @Expose
    var orderType: Int? = null

    @SerializedName("paymentType")
    @Expose
    var paymentType: Int? = null

    @SerializedName("orderNumber")
    @Expose
    var orderNumber: String? = null

    @SerializedName("dropOffAddress")
    @Expose
    var dropOffAddress: String? = null

    @SerializedName("buyerRateCourierValue")
    @Expose
    var buyerRateCourierValue: Float? = null

    @SerializedName("buyerRateOrder")
    @Expose
    var buyerRateOrder: Boolean = false

    @SerializedName("createdAt")
    @Expose
    var createdAt: String? = null
    fun handleDropOffDetails(): String? {
        return Parser.handleOrderDropOff(
            dropOffDetails!!
        )
    }

}
