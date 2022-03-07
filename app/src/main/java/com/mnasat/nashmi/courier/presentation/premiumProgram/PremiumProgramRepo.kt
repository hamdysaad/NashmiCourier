package com.mnasat.nashmi.courier.presentation.premiumProgram

import base.shgardi.basestructure.data_layer.DataLayerFactory
import base.shgardi.basestructure.data_layer.ErrorString
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.data.remote.BaseRepository
import com.mnasat.nashmi.courier.presentation.premiumProgram.model.GetCityResponse
import com.mnasat.nashmi.courier.presentation.premiumProgram.model.GetGovernmentResponse
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

class PremiumProgramRepo(val apiServices: ApiServices) : BaseRepository() {

    suspend fun getGovernment(): Resource<GetGovernmentResponse> {
        return suspendCoroutine { continuation ->
            DataLayerFactory.withDeferred {
                apiServices.getGovernmentsAsync()
            }.addOnSuccess {
                continuation.resume(Resource.success(it))
            }.addOnError {
                continuation.resume(Resource.error(it ?: ErrorString(null)))
            }.run()
        }
    }

    suspend fun getCities(governmentId: Int): Resource<GetCityResponse> {
        return suspendCoroutine { continuation ->
            DataLayerFactory.withDeferred {
                apiServices.getCitiesAsync(governmentId)
            }.addOnSuccess {
                continuation.resume(Resource.success(it))
            }.addOnError {
                continuation.resume(Resource.error(it ?: ErrorString(null)))
            }.run()
        }
    }
}