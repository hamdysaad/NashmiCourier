package com.mnasat.nashmi.courier.presentation.premiumProgram.utils

import com.mnasat.nashmi.courier.presentation.utiles.getAppLanguage
import java.util.Locale

fun getNumLocalization(num: Int): String = if (getAppLanguage() == "en-US")
    String.format(Locale("en"), "%d", num)
else
    String.format(Locale("ar"), "%d", num)

