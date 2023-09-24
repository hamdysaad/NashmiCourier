package com.mnasat.nashmi.courier.data.updatelocation.repository

import com.mnasat.nashmi.courier.data.updatelocation.models.UpdateLocationAPIModel
import com.shgardi.network.NetworkResource

interface UpdateLocationRepository {

    suspend fun updateLocation(request: UpdateLocationAPIModel): NetworkResource<Unit>

}