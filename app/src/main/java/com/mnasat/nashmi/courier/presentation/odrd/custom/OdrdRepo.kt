package com.mnasat.nashmi.courier.presentation.odrd.custom

import base.shgardi.basestructure.App
import base.shgardi.basestructure.app_base.auth.ShgardiAuthenticate
import base.shgardi.basestructure.data_layer.BaseRepository
import base.shgardi.basestructure.data_layer.DataLayerFactory
import base.shgardi.basestructure.data_layer.ErrorString
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.presentation.odrd.provider.response.VehicleResponse
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.dto.GetGovernmentResponse
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

@Singleton
class OdrdRepo @Inject constructor(
    shgardiAuthenticate: ShgardiAuthenticate,
    app: App,
    val apiServices: ApiServices
) : BaseRepository(
    shgardiAuthenticate,
    app
) {

    suspend fun getVehicle(vehicleId: String = "ec01a967-f125-47f6-8512-0cd4870cb9be"): Resource<VehicleResponse> {
        return suspendCoroutine { continuation ->
            DataLayerFactory.withDeferred {
                apiServices.getVehicleAsync(vehicleId)
            }.addOnSuccess {
                continuation.resume(Resource.success(it))
            }.addOnError {
                continuation.resume(Resource.error(it ?: ErrorString(null)))
            }.run()
        }
    }

}