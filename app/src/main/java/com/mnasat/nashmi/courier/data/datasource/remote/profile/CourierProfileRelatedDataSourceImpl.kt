package com.mnasat.nashmi.courier.data.datasource.remote.profile

import com.shgardi.network.NetworkResource
import com.shgardi.network.remoteDataLayerOf
import com.mnasat.nashmi.courier.data.models.responses.DriverStatusResponse
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.data.remote.PermitService
import com.mnasat.nashmi.courier.domain.models.requests.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.domain.models.responses.CitcDriverResponse
import com.mnasat.nashmi.courier.domain.models.responses.DriverAreaCityResponse
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class CourierProfileRelatedDataSourceImpl @Inject constructor(
    private val api: ApiServices,
    private val permitService: PermitService,
    private val dispatcher: CoroutineDispatcher
) : CourierProfileRelatedDataSource {

    override suspend fun getCourierCityArea(): NetworkResource<DriverAreaCityResponse?> {
        return withContext(dispatcher) {
            remoteDataLayerOf { api.getDriverAreaCity() }.run()
        }
    }

    override suspend fun getDriverStatus(): NetworkResource<DriverStatusResponse?> {
        return withContext(dispatcher) {
            remoteDataLayerOf {
                api.getDriverStatus()
            }.run()
        }
    }

    override suspend fun setDriverStatus(status: ChangeDriverStatusModel): NetworkResource<DriverStatusResponse?> {
        return withContext(dispatcher){
            remoteDataLayerOf {
                api.setDriverStatus(status)
            }.run()
        }
    }

    override suspend fun getMCITCDriverStatus(): NetworkResource<CitcDriverResponse?> {
        return withContext(dispatcher) {
            remoteDataLayerOf {
                permitService.getMCITCDriverStatus()
            }.run()
        }
    }
}