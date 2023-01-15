package com.mnasat.nashmi.courier.domain.models.responses

import com.shgardi.network.AppBaseResponse

class CitcDriverResponse(
    val response: CitcResponse
) : AppBaseResponse()

class CitcResponse(
    val status: String,
    val isShownRegisterLink: Boolean
)