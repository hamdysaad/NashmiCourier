package com.mnasat.nashmi.courier.domain.models.responses

import base.shgardi.basestructure.app_base.data.AppBaseResponse

class CitcDriverResponse(
    val response: CitcResponse
) : AppBaseResponse()

class CitcResponse(
    val status: String,
    val isShownRegisterLink: Boolean
)