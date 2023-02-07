package com.mnasat.nashmi.courier.presentation.odrd.custom


import base.shgardi.basestructure.data_layer.BaseRepository
import com.mnasat.nashmi.courier.clean.domain.useCases.base.NashmiApplication
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.presentation.odrd.provider.ProviderUtils
import com.mnasat.nashmi.courier.presentation.odrd.provider.request.CreateVehicleBody
import com.mnasat.nashmi.courier.presentation.odrd.provider.response.FleetTokenResponse
import com.mnasat.nashmi.courier.presentation.odrd.provider.response.TokenResponse
import com.mnasat.nashmi.courier.presentation.odrd.provider.response.VehicleResponse
import com.shgardi.auth.domain.RefreshTokenUseCase
import com.shgardi.basecore.App
import com.shgardi.basecore.pref.ShgardiAuthenticate
import com.shgardi.network.DataLayerFactory
import com.shgardi.network.ErrorString
import com.shgardi.network.NetworkResource
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

@Singleton
class OdrdRepo @Inject constructor(
    shgardiAuthenticate: ShgardiAuthenticate,
    refreshTokenUseCase: RefreshTokenUseCase,
    app: App,
    val apiServices: ApiServices
) : BaseRepository(
    shgardiAuthenticate,
    app,
    refreshTokenUseCase
) {
    private val odrdURL = ProviderUtils.getProviderBaseUrl(NashmiApplication.context)


    suspend fun getVehicle(vehicleId: String): NetworkResource<VehicleResponse> {
        return suspendCoroutine { continuation ->
            DataLayerFactory.withDeferred {
                apiServices.getVehicleAsync(odrdURL + "vehicle/$vehicleId")
            }.addOnSuccess {
                continuation.resume(NetworkResource.success(it))
            }.addOnError {
                continuation.resume(NetworkResource.error(it ?: ErrorString(null)))
            }.run()
        }
    }

    suspend fun getToken(vehicleId: String): NetworkResource<FleetTokenResponse> {
        return suspendCoroutine { continuation ->
            DataLayerFactory.withDeferred {
                apiServices.getFleetTokenAsync(odrdURL + "token/driver/$vehicleId")
            }.addOnSuccess {
                continuation.resume(NetworkResource.success(it))
            }.addOnError {
                continuation.resume(NetworkResource.error(it ?: ErrorString(null)))
            }.run()
        }
    }

    suspend fun createVehicle(body: CreateVehicleBody): NetworkResource<VehicleResponse> {
        return suspendCoroutine { continuation ->
            DataLayerFactory.withDeferred {
                apiServices.createVehicleAsync(odrdURL + "vehicle/new", body)
            }.addOnSuccess {
                continuation.resume(NetworkResource.success(it))
            }.addOnError {
                continuation.resume(NetworkResource.error(it ?: ErrorString(null)))
            }.run()
        }
    }

}
