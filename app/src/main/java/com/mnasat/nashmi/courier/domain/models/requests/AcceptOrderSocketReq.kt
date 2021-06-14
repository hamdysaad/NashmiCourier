package com.mnasat.nashmi.courier.domain.models.requests

import com.mnasat.nashmi.courier.presentation.models.OrderModel

class AcceptOrderSocketReq(val orderModel: OrderModel, val fromQueue: Boolean) {
}