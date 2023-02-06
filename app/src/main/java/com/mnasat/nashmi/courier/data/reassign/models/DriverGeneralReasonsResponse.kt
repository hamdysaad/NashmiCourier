package com.mnasat.nashmi.courier.data.reassign.models

import com.mnasat.nashmi.courier.data.remote.configrations.AppBaseResponse
import com.shgardi.basecore.data.utils.localization.LocalizationUtils

data class DriverGeneralReasonsResponse(
    val response: List<Reason>
) : AppBaseResponse() {

    data class Reason(
        val name: String = "",
        val isActive: Boolean = false,
        val nameAr: String = "",
        val nameEn: String = "",
        val generalType: String = "",
        val generalTypeValue: Int,
        val id: String
    ) {
        fun getLocalizedName(): String {
            return if (LocalizationUtils.isEnglish()) nameEn else nameAr
        }
    }
}