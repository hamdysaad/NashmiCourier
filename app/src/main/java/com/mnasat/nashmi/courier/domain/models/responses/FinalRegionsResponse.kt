package com.mnasat.nashmi.courier.domain.models.responses

import com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.dialogs.model.Response


class FinalRegionsResponse(
    var message: String? = "",
    var response: List<Response>? = listOf(),
    var status: String? = ""
)