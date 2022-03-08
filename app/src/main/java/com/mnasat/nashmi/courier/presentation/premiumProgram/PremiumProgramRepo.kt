package com.mnasat.nashmi.courier.presentation.premiumProgram

import base.shgardi.basestructure.data_layer.DataLayerFactory
import base.shgardi.basestructure.data_layer.ErrorString
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.data.remote.BaseRepository
import com.mnasat.nashmi.courier.domain.models.responses.GetGeneralConfigurationResponse
import com.mnasat.nashmi.courier.presentation.premiumProgram.data.models.GuaranteeConfigurationResponse
import com.mnasat.nashmi.courier.presentation.premiumProgram.model.GetGovernmentResponse
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

class PremiumProgramRepo(val apiServices: ApiServices) : BaseRepository() {

    var response:GuaranteeConfigurationResponse? = null

    suspend fun getGovernment(): Resource<GetGovernmentResponse> {
        return suspendCoroutine { continuation ->
            DataLayerFactory.withDeferred {
                apiServices.getGovernmentByCountryAsync()
            }.addOnSuccess {
                continuation.resume(Resource.success(it))
            }.addOnError {
                continuation.resume(Resource.error(it ?: ErrorString(null)))
            }.run()
        }
    }

    suspend fun getGuaranteeConfiguration(): Resource<GuaranteeConfigurationResponse> {
        return suspendCoroutine { continuation ->
            DataLayerFactory.withDeferred {
                apiServices.getGuaranteeConfiguration()
            }.addOnSuccess {
                response = it
                continuation.resume(Resource.success(it))
            }.addOnError {
                continuation.resume(Resource.error(it ?: ErrorString(null)))
            }.run()
        }
    }
}