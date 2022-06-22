package com.mnasat.nashmi.courier.data.datasource.remote.profile

import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.remoteDataLayerOf
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.domain.models.responses.CitcDriverResponse
import com.mnasat.nashmi.courier.domain.models.responses.DriverAreaCityResponse
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class CourierProfileRelatedDataSourceImpl(
    private val api: ApiServices,
    private val dispatcher: CoroutineDispatcher
) : CourierProfileRelatedDataSource {
    override suspend fun getCourierCityArea(): Resource<DriverAreaCityResponse?> {
        return withContext(dispatcher) {
            remoteDataLayerOf { api.getDriverAreaCity() }.run()
        }
    }

    override suspend fun getMCITCDriverStatus(id: String): Resource<CitcDriverResponse?> {
        return withContext(dispatcher) {
            remoteDataLayerOf {
                api.getMCITCDriverStatus(id)
            }.run()
        }
    }
}