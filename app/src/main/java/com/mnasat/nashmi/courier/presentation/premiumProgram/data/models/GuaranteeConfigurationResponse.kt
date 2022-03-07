package com.mnasat.nashmi.courier.presentation.premiumProgram.data.models


import com.google.gson.annotations.SerializedName

data class GuaranteeConfigurationResponse(
    @SerializedName("message")
    var message: String?,
    @SerializedName("response")
    var guaranteeConfigurationItem: List<GuaranteeConfigurationItem>?,
    @SerializedName("status")
    var status: String?
)