package com.mnasat.nashmi.courier.data.repositories.profile

import com.shgardi.network.NetworkResource
import com.mnasat.nashmi.courier.data.datasource.remote.profile.CourierProfileRelatedDataSource
import com.mnasat.nashmi.courier.data.models.responses.DriverStatusResponse
import com.mnasat.nashmi.courier.domain.models.requests.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.domain.models.responses.CitcDriverResponse
import com.mnasat.nashmi.courier.domain.models.responses.DriverAreaCity
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import javax.inject.Inject

class CourierProfileRelatedRepositoryImpl @Inject constructor(
    private val profileRelatedDataSource: CourierProfileRelatedDataSource,
    private val dispatcher: CoroutineDispatcher
) : CourierProfileRelatedRepository {

    override suspend fun getCourierCityArea(): NetworkResource<DriverAreaCity> {
        return withContext(dispatcher) {
            profileRelatedDataSource.getCourierCityArea().map { it!!.response ?: DriverAreaCity() }
        }
    }

    override suspend fun getDriverStatus(): NetworkResource<DriverStatusResponse.DriverStatus> {
        return withContext(dispatcher) {
            profileRelatedDataSource.getDriverStatus().map { it!!.response!! }
        }
    }

    override suspend fun setDriverStatus(status: ChangeDriverStatusModel): NetworkResource<DriverStatusResponse.DriverStatus> {
        return withContext(dispatcher) {
            profileRelatedDataSource.setDriverStatus(status).map { it!!.response!! }
        }
    }

    override suspend fun getMCITCDriverStatus(): NetworkResource<CitcDriverResponse> {
        return withContext(dispatcher) {
            profileRelatedDataSource.getMCITCDriverStatus().map { it!! }
        }
    }


}