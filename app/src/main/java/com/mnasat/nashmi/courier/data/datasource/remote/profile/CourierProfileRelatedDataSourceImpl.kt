package com.mnasat.nashmi.courier.data.datasource.remote.profile

import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.remoteDataLayerOf
import com.mnasat.nashmi.courier.data.models.responses.DriverStatusResponse
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.data.remote.PermitService
import com.mnasat.nashmi.courier.domain.models.requests.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.domain.models.responses.CitcDriverResponse
import com.mnasat.nashmi.courier.domain.models.responses.DriverAreaCityResponse
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class CourierProfileRelatedDataSourceImpl(
    private val api: ApiServices,
    private val permitService: PermitService,
    private val dispatcher: CoroutineDispatcher
) : CourierProfileRelatedDataSource {

    override suspend fun getCourierCityArea(): Resource<DriverAreaCityResponse?> {
        return withContext(dispatcher) {
            remoteDataLayerOf { api.getDriverAreaCity() }.run()
        }
    }

    override suspend fun getDriverStatus(): Resource<DriverStatusResponse?> {
        return withContext(dispatcher) {
            remoteDataLayerOf {
                api.getDriverStatus()
            }.run()
        }
    }

    override suspend fun setDriverStatus(status: ChangeDriverStatusModel): Resource<DriverStatusResponse?> {
        return withContext(dispatcher){
            remoteDataLayerOf {
                api.setDriverStatus(status)
            }.run()
        }
    }

    override suspend fun getMCITCDriverStatus(): Resource<CitcDriverResponse?> {
        return withContext(dispatcher) {
            remoteDataLayerOf {
                permitService.getMCITCDriverStatus()
            }.run()
        }
    }
}