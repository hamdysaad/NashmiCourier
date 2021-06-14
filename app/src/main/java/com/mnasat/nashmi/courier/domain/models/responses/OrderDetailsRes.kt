package com.mnasat.nashmi.courier.domain.models.responses

import com.mnasat.nashmi.courier.data.remote.configrations.AppBaseResponse
import com.mnasat.nashmi.courier.presentation.models.OrderModel

class OrderDetailsRes : AppBaseResponse() {

    val response: Response? = null

    class Response {
        var order: OrderModel? = null
    }

}
