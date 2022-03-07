package com.mnasat.nashmi.courier.presentation.premiumProgram.data.models


import com.google.gson.annotations.SerializedName
import com.mnasat.nashmi.courier.data.remote.configrations.AppBaseResponse

data class GuaranteeConfigurationResponse(

    @SerializedName("response")
    var guaranteeConfigurationItem: List<GuaranteeConfigurationItem>?
) : AppBaseResponse()