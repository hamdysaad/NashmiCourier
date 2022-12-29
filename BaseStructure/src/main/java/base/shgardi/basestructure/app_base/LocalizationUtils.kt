package base.shgardi.basestructure.app_base

import android.content.Context
import base.shgardi.basestructure.localization.LocaleHelper
//import com.appizona.yehiahd.fastsave.FastSave
import java.util.*

 object LocalizationUtils {
     var ARABIC_LANG_CODE = "ar"
     var ENGLISH_LANG_CODE = "en"

     fun getAppLanguage(): String {
         return Locale.getDefault().language
     }

     fun getLanguageHeaderRequest(): String {
         return when (Locale.getDefault().language) {
             "en" -> ENGLISH_US
             else -> ARABIC_SAUDIA
         }
     }

     fun changeAppLang(context: Context){
         if (Locale.getDefault().language == "en") {
             LocaleHelper.setLocale(context, ARABIC_LANG_CODE)
         } else {
             LocaleHelper.setLocale(context, ENGLISH_LANG_CODE)
         }

     }


 }

