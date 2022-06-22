package com.mnasat.nashmi.courier.data.repositories.profile

import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.data.models.responses.DriverStatusResponse
import com.mnasat.nashmi.courier.domain.models.requests.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.domain.models.responses.CitcDriverResponse
import com.mnasat.nashmi.courier.domain.models.responses.DriverAreaCity
import com.mnasat.nashmi.courier.domain.models.responses.DriverAreaCityResponse

interface CourierProfileRelatedRepository {

    suspend fun getCourierCityArea(): Resource<DriverAreaCity>

    suspend fun getDriverStatus(): Resource<DriverStatusResponse.DriverStatus>

    suspend fun setDriverStatus(status: ChangeDriverStatusModel): Resource<DriverStatusResponse.DriverStatus>

    suspend fun getMCITCDriverStatus(id: String) : Resource<CitcDriverResponse>

}