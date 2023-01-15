package com.mnasat.nashmi.courier.domain.models.responses

import androidx.annotation.Keep
import com.shgardi.network.AppBaseResponse

@Keep
data class GetGeneralConfigurationResponse (
    val response: GeneralConfig?,
): AppBaseResponse()