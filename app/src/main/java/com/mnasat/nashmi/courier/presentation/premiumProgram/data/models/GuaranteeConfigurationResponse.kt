package com.mnasat.nashmi.courier.presentation.premiumProgram.data.models


import com.google.gson.annotations.SerializedName
import com.mnasat.nashmi.courier.data.remote.configrations.AppBaseResponse
import com.mnasat.nashmi.courier.presentation.utiles.getAppLanguage

data class GuaranteeConfigurationResponse(

    @SerializedName("response")
    var guaranteeConfigurationItemList: List<GuaranteeConfigurationItem>?
) : AppBaseResponse() {

    //set GuaranteeConfigurations
    fun getGguaranteeConfigurationTerms(): List<String> {
        val listConfigs = mutableListOf<String>()
        guaranteeConfigurationItemList?.forEach {
            //set GuaranteeConfigurations
            if (getAppLanguage() == "en")
                it.name?.en?.let { it1 -> listConfigs.add("- ".plus(it1)) }
            else
                it.name?.ar?.let { it1 -> listConfigs.add("- ".plus(it1)) }
        }
        return listConfigs
    }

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