package com.mnasat.nashmi.courier.domain.models.responses

class GetNewRunningOrdersResponse(
    var message: String? = "",
    var response: List<NewRunningOrdersResponse>? = listOf(),
    var status: String? = ""
)