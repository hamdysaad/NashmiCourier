package base.shgardi.basestructure.data_layer.models.response.rate

import base.shgardi.basestructure.app_base.data.AppBaseResponse

class LastUnratedOrderResponse : AppBaseResponse() {
    val response: Response? = null



    data class Response(
        val orderId: String,
        val orderType: Int,
        val orderNumber: String,

        val driverId: String,
        val userId: String,

        val userName: String?,//If it called from user then consider userName is driverName
        val userProfilePictureUrl: String?,//If it called from user then consider userImage is driverImage

        val partnerId: String?,
        val storeId: String?,
        val storeName: String?,
        val storeProfilePictureUrl: String?
    )

}

