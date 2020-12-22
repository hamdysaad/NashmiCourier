package com.mnasat.nashmi.courier.revamp.home.order_details

import com.mnasat.nashmi.courier.revamp.order.OrderModel

class AcceptOrderSocketReq(val orderModel: OrderModel, val fromQueue: Boolean) {
}