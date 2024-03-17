package com.mnasat.nashmi.courier.domain.models.responses

import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.models.OrderType
import com.shgardi.basecore.enums.OrderStatusEnum

data class RunningOrdersResponse(
    var createdAt: String? = "",
    var dropOffLocation: PickupLocation? = PickupLocation(),
    var dropOff_Details: String? = "",
    var femaleFee: Double? = 0.0,
    var finalTotal: Double? = 0.0,
    var id: String? = "",
    var buyerId: String? = "",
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
    var cashFromCustomer: Float? = 0f,
    var cashToStore: Float? = 0f,
    var deliveryFee: Float? = 0f,
    var extraFee: Float? = 0f,
    var estimatingOrderPrice: Int? = 0,
    var orderPaymentInfo: OrderPaymentInfo?,
    var orderUserInfo: OrderUserInfo?,
    val unReadMessageCount: Int?,
    val deliveryType: Int?,
    var isNotifyArrivingToDropFor45minutes: Boolean? = false,
    var isNotifyArrivingToDropOff: Boolean? = false,
    var isNotifyArrivingToPackagePickup: Boolean? = false,
){
    fun isUserInfoDimmed(): Boolean {
        val orderType = orderType ?: OrderType.FOOD
        val orderStatus = orderStatus ?: OrderStatusEnum.SUBMITTED
        return  OrderModel.isUserInfoDimmed(orderType , orderStatus)
    }

}
