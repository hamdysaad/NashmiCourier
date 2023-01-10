package com.mnasat.nashmi.courier.presentation.odrd.custom

import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.presentation.odrd.provider.request.CreateVehicleBody
import com.mnasat.nashmi.courier.presentation.odrd.provider.response.TokenResponse
import com.mnasat.nashmi.courier.presentation.odrd.provider.response.VehicleResponse
import javax.inject.Inject

class OdrdUseCase @Inject constructor(private val odrdRepo: OdrdRepo) {


    suspend fun getVehicle(vehicleId: String): Resource<VehicleResponse> {
        return odrdRepo.getVehicle(vehicleId)
    }

    suspend fun getToken(vehicleId: String): Resource<TokenResponse> {
        return odrdRepo.getToken(vehicleId)
    }

    suspend fun createVehicle(vehicleId: String): Resource<VehicleResponse> {
        val body= CreateVehicleBody(vehicleId)
        return odrdRepo.createVehicle(body)
    }
}