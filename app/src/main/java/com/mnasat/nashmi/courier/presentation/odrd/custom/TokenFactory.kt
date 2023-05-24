//package com.mnasat.nashmi.courier.presentation.odrd.custom
//
//import com.google.android.libraries.mapsplatform.transportation.driver.api.base.data.AuthTokenContext
//import com.mnasat.nashmi.courier.clean.domain.useCases.base.NashmiApplication
//import com.mnasat.nashmi.courier.presentation.utiles.DateUtils
//import com.mnasat.nashmi.courier.presentation.utiles.checkInternet
//import com.mnasat.nashmi.courier.presentation.utiles.isInternetConnected
//import javax.inject.Inject
//import javax.inject.Singleton
//
//@Singleton
//class TokenFactory @Inject constructor(
//    private val viewModel: OdrdViewModel,
//    private val odrdPref: OdrdPref
//) : AuthTokenContext.AuthTokenFactory {
//
//    private var expiryTimeMs: Long = 0
//    private var token: String? = null
//
//    private val vehicleId: String
//        get() = odrdPref.getVehicleId()
//
//    override fun getToken(authTokenContext: AuthTokenContext): String {
//        if (DateUtils.currentTimeMillis() > expiryTimeMs || vehicleId != authTokenContext.vehicleId) {
//            fetchNewToken(vehicleId) {
//
//            }
//        }
//        return token ?: ""
//    }
//
//    fun fetchNewToken(vehicleId: String, onSuccess: (() -> Unit)? = null) {
//        if (!isInternetConnected(NashmiApplication.context))
//            return
//
//        viewModel.getToken(vehicleId) {
//            if (it == null) {
//                OdrdLog.d("Token Generating failed")
//                return@getToken
//            }
//
//            val fiveSeconds = ( 5 ).toLong()
//
//            token = it.response.token
//            expiryTimeMs = it.response.expirationTimestampMs - fiveSeconds
//            OdrdLog.d("Token Generated Success")
//            onSuccess?.invoke()
//        }
//    }
//}