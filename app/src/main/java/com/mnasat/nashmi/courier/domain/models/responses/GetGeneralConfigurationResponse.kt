package com.mnasat.nashmi.courier.domain.models.responses

import com.google.errorprone.annotations.Keep

@Keep
data class GetGeneralConfigurationResponse (
    val message: String,
    val response: GeneralConfig?,
    val status: String
)