package com.mnasat.nashmi.courier.model.generalConfiguration

import com.mnasat.nashmi.courier.presentation.models.GeneralConfig

data class GeneralConfigurationResponse(
    val message: String,
    val response: GeneralConfig?,
    val status: String
)