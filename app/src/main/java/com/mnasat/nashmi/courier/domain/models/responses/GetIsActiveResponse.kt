package com.mnasat.nashmi.courier.domain.models.responses

class GetIsActiveResponse(
    var message: String = "",
    var isActiveResponse: IsActiveResponse = IsActiveResponse(),
    var status: String = ""
)