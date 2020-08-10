package com.mnasat.nashmi.courier.revamp.home.order_panel

import com.mnasat.nashmi.courier.revamp.base_integration.data.AppBaseResponse
import com.mnasat.nashmi.courier.revamp.order.OrderModel

class OrderQueueResponse : AppBaseResponse() {

    var response: ArrayList<OrderModel?> ? = null
}