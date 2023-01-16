package com.mnasat.nashmi.courier.data.repositories.repositries

import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.shgardi.network.remoteDataLayerOf
import javax.inject.Inject

class HitMapRepository @Inject constructor(private val apiService: ApiServices)  {

    suspend fun getHeatPoint(latitude: Double, longitude: Double): Any {
        return remoteDataLayerOf {
            apiService.getOrdersHitMapAsync(latitude, longitude)
        }.run()
    }


}