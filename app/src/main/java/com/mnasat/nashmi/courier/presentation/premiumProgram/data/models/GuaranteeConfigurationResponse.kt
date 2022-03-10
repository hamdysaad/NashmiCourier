package com.mnasat.nashmi.courier.presentation.premiumProgram.data.models


import com.google.gson.annotations.SerializedName
import com.mnasat.nashmi.courier.data.remote.configrations.AppBaseResponse
import com.mnasat.nashmi.courier.presentation.utiles.getAppLanguage

data class GuaranteeConfigurationResponse(

    @SerializedName("response")
    var guaranteeConfigurationItemList: List<GuaranteeConfigurationItem>?
) : AppBaseResponse() {

    fun isMeetRequired(): Boolean {
        var isMeetRequired = true
//        guaranteeConfigurationItemList?.forEach {
//            if (it.meetRequired == false) {
//                isMeetRequired = false
//                return@forEach
//            }
//        }
        return isMeetRequired
    }
}