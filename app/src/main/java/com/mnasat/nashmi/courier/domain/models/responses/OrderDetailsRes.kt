package com.mnasat.nashmi.courier.domain.models.responses

import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.shgardi.network.AppBaseResponse

class OrderDetailsRes : AppBaseResponse() {

    val response: Response? = null

    class Response {
        var order: OrderModel? = null
    }

}
