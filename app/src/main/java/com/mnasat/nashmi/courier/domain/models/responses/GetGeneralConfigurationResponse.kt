package com.mnasat.nashmi.courier.domain.models.responses


data class GetGeneralConfigurationResponse (
    val message: String,
    val response: GeneralConfig?,
    val status: String
)