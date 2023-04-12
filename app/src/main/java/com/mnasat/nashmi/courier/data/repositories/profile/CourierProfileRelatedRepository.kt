package com.mnasat.nashmi.courier.data.repositories.profile


import com.mnasat.nashmi.courier.data.models.responses.DriverStatusResponse
import com.mnasat.nashmi.courier.domain.models.requests.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.domain.models.responses.CitcDriverResponse
import com.mnasat.nashmi.courier.domain.models.responses.DriverAreaCity
import com.shgardi.network.NetworkResource

interface CourierProfileRelatedRepository {

    suspend fun getCourierCityArea(): NetworkResource<DriverAreaCity>

    suspend fun getDriverStatus(): NetworkResource<DriverStatusResponse.DriverStatus>

    suspend fun setDriverStatus(status: ChangeDriverStatusModel): NetworkResource<DriverStatusResponse.DriverStatus>

    suspend fun getMCITCDriverStatus() : NetworkResource<CitcDriverResponse>

}