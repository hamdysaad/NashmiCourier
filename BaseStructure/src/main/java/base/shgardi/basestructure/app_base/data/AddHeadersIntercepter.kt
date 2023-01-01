package base.shgardi.basestructure.app_base.data

import base.shgardi.basestructure.app_base.LocalizationUtils
import base.shgardi.basestructure.app_base.auth.AuthData
import base.shgardi.basestructure.app_base.auth.ShgardiAuthenticate
import okhttp3.Request
import java.util.*

object AddHeadersIntercepter {


    fun addHeaderToRequest(
        builder: Request.Builder?,
        authData: ShgardiAuthenticate

    ): Request.Builder? {

        builder ?: return null

        val headers = getHeaders(authData)

        headers?.forEach {
            builder.header(it.key, it.value)
        }

        return builder
    }


    fun getHeaders(authenticate: ShgardiAuthenticate): HashMap<String, String>? {
        val token = authenticate.getAccessToken()
        return HashMap<String, String>().apply {
            put("TimeZone", getCurrentTimezoneOffset())
            put("Authorization", "Bearer $token")
            put("Accept-Language", LocalizationUtils.getLanguageHeaderRequest())
            put("Api-Key", "992955da-81c6-4725-b6bd-e15423b42ce7")
            put("Connection", "close")
        }
    }

    private fun getCurrentTimezoneOffset(): String {
        val tz = TimeZone.getDefault()
        val cal = GregorianCalendar.getInstance(tz)

        val offsetInMillis = tz.getOffset(cal.timeInMillis)

        return (offsetInMillis / 3600000).let { it.toString() }
    }
}