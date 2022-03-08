package com.mnasat.nashmi.courier.presentation.premiumProgram.data.models


import com.google.gson.annotations.SerializedName
import com.mnasat.nashmi.courier.presentation.utiles.getAppLanguage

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
) {
    fun getName(): String? = if (getAppLanguage() == "en") description?.en else name?.ar
    fun getDescription(): String? = if (getAppLanguage() == "en") description?.en else name?.ar

}