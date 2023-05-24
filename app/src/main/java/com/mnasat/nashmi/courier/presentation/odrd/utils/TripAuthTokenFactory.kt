///* Copyright 2022 Google LLC
// *
// * Licensed under the Apache License, Version 2.0 (the "License");
// * you may not use this file except in compliance with the License.
// * You may obtain a copy of the License at
// *
// *     https://www.apache.org/licenses/LICENSE-2.0
// *
// * Unless required by applicable law or agreed to in writing, software
// * distributed under the License is distributed on an "AS IS" BASIS,
// * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
// * See the License for the specific language governing permissions and
// * limitations under the License.
// */
//package com.mnasat.nashmi.courier.presentation.odrd.utils
//
//import android.app.Application
//import com.google.android.libraries.mapsplatform.transportation.driver.api.base.data.AuthTokenContext
//import com.google.android.libraries.navigation.RoadSnappedLocationProvider
//import com.mnasat.nashmi.courier.presentation.odrd.custom.OdrdLog
//import com.mnasat.nashmi.courier.presentation.odrd.provider.ProviderUtils
//import com.mnasat.nashmi.courier.presentation.odrd.provider.service.LocalProviderService
//import com.mnasat.nashmi.courier.presentation.utiles.DateUtils
//import java.util.concurrent.ExecutionException
//import java.util.concurrent.Executor
//
//internal class TripAuthTokenFactory(
//    application: Application,
//    executor: Executor,
//    roadSnappedLocationProvider: RoadSnappedLocationProvider
//) : AuthTokenContext.AuthTokenFactory {
//    private var token: String? = null
//    private var expiryTimeMs: Long = 0
//    private var vehicleId: String? = null
//    private val providerService: LocalProviderService = LocalProviderService(
//        LocalProviderService.createRestProvider(
//            ProviderUtils.getProviderBaseUrl(application)
//        ),
//        executor,
//        roadSnappedLocationProvider
//    )
//
//    override fun getToken(context: AuthTokenContext): String {
//        val vehicleId = context.vehicleId!!
//
//        if (DateUtils.currentTimeMillis() > expiryTimeMs || vehicleId != this.vehicleId) {
//            fetchNewToken(vehicleId)
//        }
//        return token!!
//    }
//
//    private fun fetchNewToken(vehicleId: String) {
//
//
//        try {
//            val tokenResponse = providerService.fetchAuthToken(vehicleId).get()
//            OdrdLog.d(
//                "fetchAuthToken success ",
//                "expirationTimestampMs=${tokenResponse.expirationTimestampMs}"
//            )
//
//            token = tokenResponse.token!!
//
//            // The expiry time could be an hour from now, but just to try and avoid
//            // passing expired tokens, we subtract 10 minutes from that time.
//            val tenMinutesInMillis = (10 * 60 * 1000).toLong()
//            expiryTimeMs = tokenResponse.expirationTimestampMs //- tenMinutesInMillis
//
//            this.vehicleId = vehicleId
//        } catch (e: InterruptedException) {
//            OdrdLog.e("fetchAuthToken fail ", e)
//            throw RuntimeException("Could not get auth token", e)
//        } catch (e: ExecutionException) {
//            OdrdLog.e("fetchAuthToken fail ", e)
//            throw RuntimeException("Could not get auth token", e)
//        }
//    }
//}
