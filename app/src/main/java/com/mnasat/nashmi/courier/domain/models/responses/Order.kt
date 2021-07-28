package com.mnasat.nashmi.courier.domain.models.responses
import com.mnasat.nashmi.courier.presentation.models.DropOffLocation
import com.mnasat.nashmi.courier.presentation.models.Item

data class Order(
    var buyerId: String = "",
    var date: String = "",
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
    var items: List<Item> = listOf(),
    var notes: String = "",
    var orderNumber: String = "",
    var orderStatus: Int = 0,
    var orderType: Int = 0,
    var paymentType: Int = 0,
    var pickupGeoLocation: String = "",
    var pickupLocation: PickupLocation = PickupLocation(),
    var pickupLocationDetails: String = "",
    var price: Double = 0.0,
    var promoCode: String? = "",
    var partnerPromoDiscount: Double? = 0.0,
    var storeDiscount: Double = 0.0,
    var storeDiscountCalc: Double = 0.0,
    var storeId: String? = "",
    var storeReceivables: Double = 0.0
)