package com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto


import com.google.gson.annotations.SerializedName
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.GuaranteeConfigurationItem
import com.shgardi.network.AppBaseResponse

data class GuaranteeConfigurationResponse(

    @SerializedName("response")
    var guaranteeConfigurationItemList: List<GuaranteeConfigurationItem>?
) : AppBaseResponse()