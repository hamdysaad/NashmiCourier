package com.mnasat.nashmi.courier.domain.models.responses

import com.mnasat.nashmi.courier.data.remote.configrations.AppBaseResponse
import com.mnasat.nashmi.courier.presentation.models.OrderModel

class OrderQueueResponse : AppBaseResponse() {

    var response: ArrayList<OrderModel?> ? = null
}