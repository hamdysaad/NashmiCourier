package com.mnasat.nashmi.courier.data.repositories.profile

import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.data.datasource.remote.profile.CourierProfileRelatedDataSource
import com.mnasat.nashmi.courier.domain.models.responses.CitcDriverResponse
import com.mnasat.nashmi.courier.domain.models.responses.DriverAreaCity
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class CourierProfileRelatedRepositoryImpl(
    private val profileRelatedDataSource: CourierProfileRelatedDataSource,
    private val dispatcher: CoroutineDispatcher
) : CourierProfileRelatedRepository {

    override suspend fun getCourierCityArea(): Resource<DriverAreaCity> {
        return withContext(dispatcher) {
            profileRelatedDataSource.getCourierCityArea().map { it!!.response ?: DriverAreaCity() }
        }
    }

    override suspend fun getMCITCDriverStatus(id: String): Resource<CitcDriverResponse> {
        return withContext(dispatcher) {
            profileRelatedDataSource.getMCITCDriverStatus(id).map { it!! }
        }
    }


}