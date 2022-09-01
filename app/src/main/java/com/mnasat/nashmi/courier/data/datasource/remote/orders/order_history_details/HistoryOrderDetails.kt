package com.mnasat.nashmi.courier.data.datasource.remote.orders.order_history_details

import com.google.gson.annotations.SerializedName


data class HistoryOrderDetails(
    val order: Order,
    val user: User,
    val driver: User,
    val store: User?,
    val orderRate: OrderRate?
) {

    data class User(
        val id: String,
        val fullName: String,
        val phoneNumber: String,
        @SerializedName("profilePictureUrl")
        val profilePictureURL: String? = null,
        val rate: Double
    )

    data class Order(
        val id: String,

        @SerializedName("buyerId")
        val buyerID: String,

        @SerializedName("driverId")
        val driverID: String,

        val orderNumber: String,
        val pickupLocation: Location,
        val pickupLocationDetails: String,
        val pickupGeoLocation: String,
        val dropOffLocation: Location,
        val dropOffLocationDetails: String,
        val dropOffGeoLocation: String,
        val promoCode: Any? = null,
        val orderStatus: Int,
        val price: Double,
        val finalTotal: Double,
        val distance: Double,
        val deliveryFee: Double,
        val deliveryFeeAfterDiscount: Double,
        val extraFee: Double,
        val femaleFee: Double,
        val extraStoreFee: Double,
        val orderType: Int,
        val paymentType: Int,
        val driverProfit: Float,
        val walletAction: Float,
        val deliveryPaymentType: Long,

        @SerializedName("invoiceImageUrl")
        val invoiceImageURL: String? = null,

        val notes: Any? = null,
        val storeDiscount: Double,
        val storeReceivables: Double,
        val date: String,

        @SerializedName("storeId")
        val storeID: String,

        val items: List<Item>,
        val promoDiscount: Double,
        val partnerAcceptOrder: Any? = null,

        @SerializedName("partnerId")
        val partnerID: String,

        @SerializedName("areaId")
        val areaID: Long,

        @SerializedName("areaOfWorkId")
        val areaOfWorkID: Long,

        val orderExtraInfo: Any? = null,
        val partnerPromoDiscount: Double,
        val donatedAmount: Double,

        @SerializedName("donatedPartnerId")
        val donatedPartnerID: Any? = null,

        val isStoreConfirmedPickup: Boolean,

        @SerializedName("cashbackVoucherId")
        val cashbackVoucherID: Any? = null,

        val cashbackVoucherValue: Double,
        val totalDiscount: Double,
        val cashFromCustomer: Double,
        val cashToStore: Double,

        val estimatingOrderPrice: Int? = null
    )

    data class Location(
        val latitude: Double,
        val longitude: Double
    )

    data class Item(
        val id: Long,
        val name: String,
        val quantity: Int,

        @SerializedName("imageUrl")
        val imageURL: String? = null,

        val isExtra: Boolean,
        val isFromCatalog: Boolean,
        val extraPrice: Double,
        val itemDetail: String?,
        val note: String
    )

    data class OrderRate(
        val orderUserRate: Double?
    )

}

