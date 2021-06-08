package com.mnasat.nashmi.courier.enhance_auth.auth.courierCompleteProfile.dialogs.model

import com.mnasat.nashmi.courier.domain.models.responses.City


class Response(
    var cities: List<City>? = listOf(),
    var id: Int? = 0,
    var name: String? = ""
)