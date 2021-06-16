package com.mnasat.nashmi.courier.domain.models.responses

class GetOldOrderDetailsResponse(
    var message: String = "",
    var oldOrderDetailsResponse: OldOrderDetailsResponse = OldOrderDetailsResponse(),
    var status: String = ""
)