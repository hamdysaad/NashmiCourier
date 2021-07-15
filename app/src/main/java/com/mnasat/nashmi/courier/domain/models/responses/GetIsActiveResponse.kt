package com.mnasat.nashmi.courier.domain.models.responses

class GetIsActiveResponse(
    var message: String = "",
    var response: IsActiveResponse = IsActiveResponse(),
    var status: String = ""
)