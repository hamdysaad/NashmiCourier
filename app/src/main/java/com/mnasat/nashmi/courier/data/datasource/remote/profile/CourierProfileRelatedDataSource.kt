package com.mnasat.nashmi.courier.data.datasource.remote.profile

import com.shgardi.network.NetworkResource
import com.mnasat.nashmi.courier.data.models.responses.DriverStatusResponse
import com.mnasat.nashmi.courier.domain.models.requests.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.domain.models.responses.CitcDriverResponse
import com.mnasat.nashmi.courier.domain.models.responses.DriverAreaCityResponse

interface CourierProfileRelatedDataSource {

    suspend fun getCourierCityArea(): NetworkResource<DriverAreaCityResponse?>

    suspend fun getDriverStatus(): NetworkResource<DriverStatusResponse?>

    suspend fun setDriverStatus(status: ChangeDriverStatusModel): NetworkResource<DriverStatusResponse?>
    suspend fun getMCITCDriverStatus() : NetworkResource<CitcDriverResponse?>

}