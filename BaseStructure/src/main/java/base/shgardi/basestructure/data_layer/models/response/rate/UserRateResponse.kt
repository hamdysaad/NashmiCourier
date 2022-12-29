package base.shgardi.basestructure.data_layer.models.response.rate

import base.shgardi.basestructure.app_base.data.AppBaseResponse

class UserRateResponse : AppBaseResponse(){

    val response : Response ? = null

    data class Response(
        val id: String?,
        val totalOrders: Int?,
        val totalComments: Int?,
        val calculatedRate: Float?
    )
}