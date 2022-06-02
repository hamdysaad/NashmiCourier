package com.mnasat.nashmi.courier.domain.models.responses

import com.mnasat.nashmi.courier.data.remote.configrations.AppBaseResponse

class GetOldOrderDetailsResponse(
    var response: OldOrderDetailsResponse = OldOrderDetailsResponse(),
) : AppBaseResponse()