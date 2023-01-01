package base.shgardi.basestructure.app_base.auth

import android.content.Context
import androidx.lifecycle.LiveData
import base.shgardi.basestructure.App


open class Auth(private val context: Context?, private val authPreference: AuthPreference) :
    ShgardiAuthenticate {

    val authDataLD = authPreference.getAuthDataLD()

    fun isAuth(): Boolean {
        context ?: return false
        return authPreference.getAuthData().isLoggedIn
    }

    override fun getAuthData(): AuthData {
        return authPreference.getAuthData()
    }

    override fun logout() {
        authPreference.resetAuthData()
    }

    override fun getAccessToken(): String? {
        return getAuthData().accessToken
    }

    override fun getRefreshToken(): String? {
        return getAuthData().refreshToken
    }

    override fun saveAuthData(data: AuthData?) {
        data?.let { authPreference.saveAuthData(it) }
    }

    override fun isLoggedIn(): Boolean = authPreference.isLoggedIn() ?: false


    override fun getOnAuthenticatedAbservable(): LiveData<AuthData> = authDataLD

    override fun isHasAccessTokenAndRefreshToken(): Boolean {
        return getAccessToken().isNullOrEmpty().not()
                && getRefreshToken().isNullOrEmpty().not()
    }

    companion object {
        fun getInstance(): ShgardiAuthenticate? {
            val context = App.appInstance?.getAndroidContext() ?: return null
            val authPreference = AuthPreference(context)
            return Auth(context, authPreference)

        }
    }


}