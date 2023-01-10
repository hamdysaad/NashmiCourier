package com.mnasat.nashmi.courier.presentation.odrd.custom

import base.shgardi.basestructure.base.authentication.ProfilePref
import com.google.android.libraries.mapsplatform.transportation.driver.api.base.data.AuthTokenContext
import com.mnasat.nashmi.courier.presentation.utiles.DateUtils
import javax.inject.Inject

class TokenFactory @Inject constructor(
    private val viewModel: OdrdViewModel,
    private val profilePref: ProfilePref
) : AuthTokenContext.AuthTokenFactory {

    private var expiryTimeMs: Long = 0
    private var token: String? = null

    val vehicleId: String
        get() = profilePref.getUserInfo().id ?: ""

    override fun getToken(authTokenContext: AuthTokenContext): String {
        if (DateUtils.currentTimeMillis() > expiryTimeMs || vehicleId != authTokenContext.vehicleId) {
            fetchNewToken(vehicleId)
        }
        return token ?: ""
    }


    private fun fetchNewToken(vehicleId: String) {
        viewModel.getToken(vehicleId) {
            if (it == null) {
                OdrdLog.d("Token Generating failed")
                return@getToken
            }

            token = it.token
            expiryTimeMs = it.expirationTimestampMs
            OdrdLog.d("Token Generated Success")
        }
    }
}