package com.mnasat.nashmi.courier.presentation.odrd.custom

import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.presentation.odrd.provider.response.VehicleResponse
import javax.inject.Inject

class GetVehicleUseCase @Inject constructor(private val odrdRepo: OdrdRepo) {


    suspend fun getVehicle(vehicleId: String): Resource<VehicleResponse> {
        return odrdRepo.getVehicle(vehicleId)
    }
}