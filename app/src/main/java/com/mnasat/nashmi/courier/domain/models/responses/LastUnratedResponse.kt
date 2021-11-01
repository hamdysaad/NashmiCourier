package com.mnasat.nashmi.courier.domain.models.responses

import base.shgardi.basestructure.App_base.data.AppBaseResponse

class LastUnratedResponse : AppBaseResponse() {

    val response: LastUnratedOrder? = null
}

data class LastUnratedOrder(
    val driverId: String?,
    val orderId: String?,
    val orderNumber: String?,
    val orderType: Int?,
    val partnerId: String?,
    val storeId: String?,
    val storeName: String?,
    val storeNameAr: String?,
    val storeProfilePictureUrl: String?,
    val userId: String?,
    val userName: String?,
    val userNameAr: String?,
    val userProfilePictureUrl: String?
)