package com.mnasat.nashmi.courier.model.settingsResponse

class SettingsResponse(
    var message: String? = "",
    var response: List<Response>? = listOf(),
    var status: String? = ""
)