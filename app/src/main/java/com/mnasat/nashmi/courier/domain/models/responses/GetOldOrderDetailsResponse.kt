package com.mnasat.nashmi.courier.domain.models.responses

class GetOldOrderDetailsResponse(
    var message: String = "",
    var response: OldOrderDetailsResponse = OldOrderDetailsResponse(),
    var status: String = ""
)