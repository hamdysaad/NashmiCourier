package com.mnasat.nashmi.courier.revamp.base_integration.auth

import android.content.Context
import base.shgardi.basestructure.base.BasePreferenceStorage

class AuthPreference(context: Context) : BasePreferenceStorage(context) {




    private val AUTH_DATA_ACCESS_TOKEN: String = "auth_data_id"
    private val AUTH_DATA_REFRESH_TOKEN: String = "auth_data_lang"
    private val AUTH_DATA_FULL_NAME: String = "auth_data_name"
    private val AUTH_DATA_EMAIL: String = "auth_data_email"

    fun saveAuthData(authData: AuthData) {

        putString(AUTH_DATA_ACCESS_TOKEN, authData.accessToken)
        putString(AUTH_DATA_REFRESH_TOKEN, authData.refreshToken)
        putString(AUTH_DATA_FULL_NAME, authData.fullName)
        putString(AUTH_DATA_EMAIL, authData.email)

    }

    fun getAuthData(): AuthData? {

        return AuthData(
            accessToken    = getString(AUTH_DATA_ACCESS_TOKEN, null),
            refreshToken  = getString(AUTH_DATA_REFRESH_TOKEN, null),
            fullName  =  getString(AUTH_DATA_FULL_NAME, null),
            email = getString(AUTH_DATA_EMAIL, null)
        )

    }

    fun resetAuthData() {

        putString(AUTH_DATA_ACCESS_TOKEN,null)
        putString(AUTH_DATA_REFRESH_TOKEN, null)
        putString(AUTH_DATA_FULL_NAME, null)
        putString(AUTH_DATA_EMAIL,null)
    }
}