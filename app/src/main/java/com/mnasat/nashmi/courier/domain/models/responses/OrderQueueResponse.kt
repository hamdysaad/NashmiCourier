package com.mnasat.nashmi.courier.domain.models.responses

import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.shgardi.network.AppBaseResponse

class OrderQueueResponse : AppBaseResponse() {

    var response: ArrayList<OrderModel?>? = null
}