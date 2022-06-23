package com.mnasat.nashmi.courier.data.datasource.remote.profile

import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.domain.models.responses.CitcDriverResponse
import com.mnasat.nashmi.courier.domain.models.responses.DriverAreaCityResponse

interface CourierProfileRelatedDataSource {

    suspend fun getCourierCityArea(): Resource<DriverAreaCityResponse?>
    suspend fun getMCITCDriverStatus(id: String) : Resource<CitcDriverResponse?>

}