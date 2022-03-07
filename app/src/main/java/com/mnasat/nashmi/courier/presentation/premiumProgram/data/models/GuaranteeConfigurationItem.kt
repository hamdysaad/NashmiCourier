package com.mnasat.nashmi.courier.presentation.premiumProgram.data.models


import com.google.gson.annotations.SerializedName

data class GuaranteeConfigurationItem(
    @SerializedName("description")
    var description: Description?,
    @SerializedName("guaranteeConfigurationType")
    var guaranteeConfigurationType: Int?,
    @SerializedName("iconUrl")
    var iconUrl: String?,
    @SerializedName("id")
    var id: Int?,
    @SerializedName("meetRequired")
    var meetRequired: Boolean?,
    @SerializedName("name")
    var name: Name?,
    @SerializedName("value")
    var value: String?
)