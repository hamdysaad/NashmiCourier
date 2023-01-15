package com.mnasat.nashmi.courier.domain.models.responses

import com.shgardi.network.AppBaseResponse

class GetOldOrderDetailsResponse(
    var response: OldOrderDetailsResponse = OldOrderDetailsResponse(),
) : AppBaseResponse()