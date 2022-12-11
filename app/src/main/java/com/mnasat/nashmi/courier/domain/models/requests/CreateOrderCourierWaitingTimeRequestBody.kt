package com.mnasat.nashmi.courier.domain.models.requests

class CreateOrderCourierWaitingTimeRequestBody(
    var orderId: String? = null,
    var reasonId: String?
)