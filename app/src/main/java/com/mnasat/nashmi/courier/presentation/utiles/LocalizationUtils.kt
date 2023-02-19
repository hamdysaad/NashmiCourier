package com.mnasat.nashmi.courier.presentation.utiles

import com.mnasat.nashmi.courier.clean.domain.useCases.base.NashmiApplication
import com.shgardi.basecore.data.utils.localization.LocaleHelper

fun getAppLanguage(): String {
    val mCurrentActivity = (NashmiApplication.context as? NashmiApplication)?.mCurrentActivity
    return when (LocaleHelper.getLanguage(mCurrentActivity)) {
        "en" -> "en-US"
        else -> "ar-SA"
    }
}
