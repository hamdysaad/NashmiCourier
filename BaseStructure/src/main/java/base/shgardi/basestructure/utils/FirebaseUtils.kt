package base.shgardi.basestructure.utils

import base.shgardi.basestructure.R
import base.shgardi.basestructure.app_base.*
import com.google.firebase.ktx.Firebase
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.ktx.remoteConfig
import com.google.firebase.remoteconfig.ktx.remoteConfigSettings
import org.json.JSONObject


var driverTerms: String? = null

var driverPrivacy: String? = null

var driverAbout: String? = ""
    get() = staticUrlsJsonObject?.get(if (LocalizationUtils.getAppLanguage() == ARABIC_SAUDIA) USER_LOCATION_URL_AR else USER_LOCATION_URL_EN)
        ?.toString()

var callUs: String? = ""
    get() = staticUrlsJsonObject?.get(CALL_US)?.toString()

var remoteConfig: FirebaseRemoteConfig? = null
var staticUrlsString: String? = ""
var staticUrlsJsonObject: JSONObject? = null


fun initFireBaseRemoteConfig(): FirebaseRemoteConfig? {
    remoteConfig = Firebase.remoteConfig
    val configSettings = remoteConfigSettings {
        minimumFetchIntervalInSeconds = 3600
    }
    remoteConfig?.setConfigSettingsAsync(configSettings)
    remoteConfig?.setDefaultsAsync(R.xml.remote_config_defaults)
    parseRemoteConfigStaticUrls(remoteConfig)
    remoteConfig?.fetchAndActivate()
    return remoteConfig
}

private fun parseRemoteConfigStaticUrls(remoteConfig: FirebaseRemoteConfig?) {
    try {
        staticUrlsString = remoteConfig?.getString(STATIC_URLS)
        staticUrlsJsonObject = staticUrlsString?.let { JSONObject(it) }
        val lang = LocalizationUtils.getAppLanguage()

        driverTerms =
            staticUrlsJsonObject?.get(if (lang == "ar") USER_TERMS_AR else USER_TERMS_EN)
                ?.toString()
        driverPrivacy =
            staticUrlsJsonObject?.get(if (lang == "ar") USER_PRIVACY_URL_AR else USER_PRIVACY_URL_EN)
                ?.toString()
        driverAbout =
            staticUrlsJsonObject?.get(if (lang == "ar") USER_LOCATION_URL_AR else USER_LOCATION_URL_EN)
                ?.toString()
        callUs = staticUrlsJsonObject?.get(CALL_US)?.toString()
    } catch (e: Exception) {
    }
}