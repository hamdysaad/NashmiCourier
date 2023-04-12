package com.mnasat.nashmi.courier.domain.models.responses

import com.mnasat.nashmi.courier.data.remote.configrations.AppBaseResponse

data class GetOrdersHitMapResponse(
    val response: List<OrdersHitMapResponse>?
) : AppBaseResponse()