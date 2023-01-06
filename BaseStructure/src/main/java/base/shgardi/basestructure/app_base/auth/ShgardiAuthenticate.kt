package base.shgardi.basestructure.app_base.auth

import androidx.lifecycle.LiveData

interface ShgardiAuthenticate {
    fun getAccessToken(): String?
    fun getRefreshToken(): String?
    fun getAuthData(): AuthData
    fun saveAuthData(authData: AuthData?)
    fun isLoggedIn(): Boolean
    fun logout()
    fun getOnAuthenticatedAbservable(): LiveData<AuthData>
    fun isHasAccessTokenAndRefreshToken(): Boolean
}