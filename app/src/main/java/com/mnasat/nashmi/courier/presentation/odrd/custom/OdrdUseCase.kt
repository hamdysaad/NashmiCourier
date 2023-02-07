package com.mnasat.nashmi.courier.presentation.odrd.custom

import com.mnasat.nashmi.courier.presentation.odrd.provider.request.CreateVehicleBody
import com.mnasat.nashmi.courier.presentation.odrd.provider.response.FleetTokenResponse
import com.mnasat.nashmi.courier.presentation.odrd.provider.response.TokenResponse
import com.mnasat.nashmi.courier.presentation.odrd.provider.response.VehicleResponse
import com.shgardi.network.NetworkResource
import javax.inject.Inject

class OdrdUseCase @Inject constructor(private val odrdRepo: OdrdRepo) {


    suspend fun getVehicle(vehicleId: String): NetworkResource<VehicleResponse> {
        return odrdRepo.getVehicle(vehicleId)
    }

    suspend fun getToken(vehicleId: String): NetworkResource<FleetTokenResponse> {
        return odrdRepo.getToken(vehicleId)
    }

    suspend fun createVehicle(vehicleId: String): NetworkResource<VehicleResponse> {
        val body= CreateVehicleBody(vehicleId)
        return odrdRepo.createVehicle(body)
    }
}