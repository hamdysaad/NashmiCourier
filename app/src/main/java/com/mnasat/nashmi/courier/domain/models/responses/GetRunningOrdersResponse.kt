package com.mnasat.nashmi.courier.domain.models.responses

class GetRunningOrdersResponse(
    var message: String? = "",
    var response: List<RunningOrdersResponse>? = listOf(),
    var status: String? = ""
)