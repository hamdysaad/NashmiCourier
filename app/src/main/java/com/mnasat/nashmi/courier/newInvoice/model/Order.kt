package com.mnasat.nashmi.courier.newInvoice.model

import android.content.Context
import com.mnasat.nashmi.courier.R

class Order(
        var areaId: Int = 0,
        var areaOfWorkId: Int = 0,
        var buyerId: String = "",
        var buyerInfo: BuyerInfo = BuyerInfo(),
        var createdAt: String = "",
        var deliveryFee: Double = 0.0,
        var deliveryFeeAfterDiscount: Double = 0.0,
        var deliveryPaymentType: Int = 0,
        var distance: Double = 0.0,
        var driverId: String = "",
        var dropOffGeoLocation: String = "",
        var dropOffLocation: DropOffLocation = DropOffLocation(),
        var dropOffLocationDetails: String = "",
        var extraFee: Double = 0.0,
        var extraStoreFee: Double = 0.0,
        var femaleFee: Double = 0.0,
        var finalTotal: Double = 0.0,
        var id: String = "",
        var invoiceImageUrl: String = "",
        var isDelivered: Boolean = false,
        var isPaid: Boolean = false,
        var items: List<Item> = listOf(),
        var notes: Any = Any(),
        var orderNumber: String = "",
        var orderStatus: Int = 0,
        var orderType: Int = 0,
        var paymentType: Int = 0,
        var pickupGeoLocation: String = "",
        var pickupLocation: PickupLocation = PickupLocation(),
        var pickupLocationDetails: String = "",
        var price: Double = 0.0,
        var promoCode: Any = Any(),
        var promoCodeId: Any = Any(),
        var promoDiscount: Double = 0.0,
        var storeDiscount: Double = 0.0,
        var storeId: String = "",
        var storeInfo: StoreInfo = StoreInfo(),
        var storeReceivables: Double = 0.0
) {
    fun handlePrice(context: Context): String = if (price <= 0.0) context.getString(R.string.to_be_determined) else price.toString()
}