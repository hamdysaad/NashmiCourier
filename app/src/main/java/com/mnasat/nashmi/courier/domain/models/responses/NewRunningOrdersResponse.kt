package com.mnasat.nashmi.courier.domain.models.responses

import android.content.Context
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.presentation.models.PaymentType

class NewRunningOrdersResponse(
    var createdAt: String? = "",
    var dropOffLocation: PickupLocation? = PickupLocation(),
    var dropOff_Details: String? = "",
    var femaleFee: Double? = 0.0,
    var finalTotal: Double? = 0.0,
    var id: String? = "",
    var isDelivered: Boolean? = false,
    var isInvoiceIssued: Boolean? = false,
    var isPaid: Boolean? = false,
    var name: String? = "",
    var orderNumber: String? = "",
    var orderStatus: Int? = 0,
    var orderType: Int? = 0,
    var paymentType: Int? = 0,
    var phoneNumber: String? = "",
    var pickupLocation: PickupLocation? = PickupLocation(),
    var pickup_Details: String? = "",
    var profileImageURL: String? = "",
    var cashFromCustomer : Float? = 0f,
    var cashToStore : Float? = 0f,
    var deliveryFee : Float? = 0f,
    var orderPaymentInfo: OrderPaymentInfo,
    var orderUserInfo: OrderUserInfo
)
