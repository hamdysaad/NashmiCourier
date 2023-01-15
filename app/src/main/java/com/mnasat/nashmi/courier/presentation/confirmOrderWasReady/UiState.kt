package com.mnasat.nashmi.courier.presentation.confirmOrderWasReady

import com.mnasat.nashmi.courier.data.models.responses.Response
import com.shgardi.basecore.data.utils.localization.LocalizationUtils

class UiState(private val response: Response?) {

    fun getName() = if (LocalizationUtils.getAppLanguage() == LocalizationUtils.ARABIC_LANG_CODE )
        response?.nameAr else response?.nameEn

    fun getModel() = response
}