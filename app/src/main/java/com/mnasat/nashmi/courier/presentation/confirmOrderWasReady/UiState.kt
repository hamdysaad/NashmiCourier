package com.mnasat.nashmi.courier.presentation.confirmOrderWasReady

import base.shgardi.basestructure.app_base.LocalizationUtils
import com.mnasat.nashmi.courier.data.models.responses.Response

class UiState(private val response: Response?) {

    fun getName() = if (LocalizationUtils.getAppLanguage() == LocalizationUtils.ARABIC_LANG_CODE )
        response?.nameAr else response?.nameEn

    fun getModel() = response
}