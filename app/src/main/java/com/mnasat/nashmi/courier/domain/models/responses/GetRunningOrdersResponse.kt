package com.mnasat.nashmi.courier.domain.models.responses

import com.mnasat.nashmi.courier.data.remote.configrations.AppBaseResponse

class GetRunningOrdersResponse(
    var response: List<RunningOrdersResponse?>? = listOf(),
) : AppBaseResponse()