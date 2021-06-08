package com.mnasat.nashmi.courier.domain.models.responses

import com.mnasat.nashmi.courier.revamp.base_integration.data.AppBaseResponse
import com.mnasat.nashmi.courier.revamp.order.OrderModel

class OrderQueueResponse : AppBaseResponse() {

    var response: ArrayList<OrderModel?> ? = null
}