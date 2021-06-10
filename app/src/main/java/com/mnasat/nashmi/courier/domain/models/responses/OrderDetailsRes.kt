package com.mnasat.nashmi.courier.domain.models.responses

import com.mnasat.nashmi.courier.revamp.base_integration.data.AppBaseResponse
import com.mnasat.nashmi.courier.revamp.order.OrderModel

class OrderDetailsRes : AppBaseResponse() {

    val response: Response? = null

    class Response {
        var order: OrderModel? = null
    }

}
