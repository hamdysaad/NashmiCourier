package com.mnasat.nashmi.courier.data.updatelocation.datasoures

import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.data.updatelocation.models.UpdateLocationAPIModel
import com.shgardi.network.AppBaseResponse
import com.shgardi.network.NetworkResource
import com.shgardi.network.remoteDataLayerOf
import javax.inject.Inject

class UpdateLocationDataSource @Inject constructor(
    private val apiServices: ApiServices
) {

    suspend fun updateLocation(request: UpdateLocationAPIModel): NetworkResource<AppBaseResponse?> {
        return remoteDataLayerOf {
            apiServices.updateDriverLocation(request)
        }.run()
    }

}