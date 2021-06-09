package com.mnasat.nashmi.courier.model.driver_has_order_or_not_response

import com.google.gson.annotations.Expose
import com.google.gson.annotations.SerializedName
import java.io.Serializable

class Order : Serializable {
    @SerializedName("id")
    @Expose
    var id: String? = null

    @SerializedName("details")
    @Expose
    var details: String? = null

    @SerializedName("orderNumber")
    @Expose
    var orderNumber: String? = null

    @SerializedName("pickupLocation")
    @Expose
    var pickupLocation: PickupLocation? = null

    @SerializedName("pickupLocationDetails")
    @Expose
    var pickupLocationDetails: String? = null

    @SerializedName("pickupGeoLocation")
    @Expose
    var pickupGeoLocation: String? = null

    @SerializedName("dropOffLocation")
    @Expose
    var dropOffLocation: DropOffLocation? = null

    @SerializedName("dropOffLocationDetails")
    @Expose
    var dropOffLocationDetails: String? = null

    @SerializedName("dropOffGeoLocation")
    @Expose
    var dropOffGeoLocation: String? = null

    @SerializedName("imageBase64String")
    @Expose
    var imageBase64String: String? = null

    @SerializedName("imageUrl")
    @Expose
    var imageUrl: String? = null

    @SerializedName("buyerId")
    @Expose
    var buyerId: String? = null

    @SerializedName("invoiceImageUrl")
    @Expose
    var invoiceImageUrl: String? = null

    @SerializedName("promoCode")
    @Expose
    var promoCode: String? = null

    @Expose
    var promoDiscount: Float? = null

    @Expose
    var shgardiDebt: Float? = null

    @Expose
    var storeDiscount: Float? = null

    @SerializedName("orderStatus")
    @Expose
    var orderStatus: Int? = null

    @SerializedName("distance")
    @Expose
    var distance: Double? = null

    @SerializedName("price")
    @Expose
    var price: Double? = null

    @SerializedName("deliveryFee")
    @Expose
    var deliveryFee: Double? = null

    @SerializedName("buyerInfo")
    @Expose
    var buyerInfo: User? = null

    @SerializedName("storeInfo")
    @Expose
    var store: Store? = null

    @SerializedName("deliveryFeeAfterDiscount")
    @Expose
    var deliveryFeeAfterDiscount: Double? = null

    @SerializedName("notes")
    @Expose
    var notes: String? = null

    @SerializedName("orderType")
    @Expose
    var orderType: String? = null

    @SerializedName("promoCodeId")
    @Expose
    var promoCodeId: String? = null

    @SerializedName("extraFee")
    @Expose
    var extraFee: Double? = 0.0

    @SerializedName("finalTotal")
    @Expose
    var finalTotal: Double? = null

    @SerializedName("storeReceivables")
    @Expose
    var storeReceivables: Double? = 0.0

    @SerializedName("extraStoreFee")
    @Expose
    var extraStoreFee = 0.0

    @SerializedName("items")
    @Expose
    var items: List<Item>? = null

    @SerializedName("isDelivered")
    @Expose
    var isDelivered = false

    @SerializedName("isPaid")
    @Expose
    var isPaid = false

    @SerializedName("paymentType")
    @Expose
    var paymentType = 0
    var extraStoreItems: List<Item>? = null

    companion object {
        private const val serialVersionUID = -2993482903897103729L
    }
}