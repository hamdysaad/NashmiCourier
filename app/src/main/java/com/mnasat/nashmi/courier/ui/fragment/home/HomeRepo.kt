package com.mnasat.nashmi.courier.ui.fragment.home

import com.mnasat.nashmi.courier.model.drivier_status.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.repo.remote.retrofit.ApiUrls
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.repo.BaseRepository

class HomeRepo : BaseRepository() {

    suspend fun getDriverStatus(): Any {
        return callApi(call = {
            ApiManager().networkInterface.getDriverStatusAsync().await()
        })
    }

    suspend fun changeDriverStatus(request: ChangeDriverStatusModel): Any {
        return callApi(call = {
            ApiManager().networkInterface.postDriverStatusAsync(request).await()
        })
    }

    suspend fun getDirectionsTo(origin: String, destination: String, key: String): Any {
        return callApi(call = {
            ApiManager().networkInterface.getDirectionToAsync(ApiUrls.GOOGLE_MAPS_DIRECTIONS_API, origin, destination, key).await()
        })
    }

    suspend fun getHeatPoint(latitude:Double,longitude:Double): Any {
        return callApi(call = {
            ApiManager().networkInterface.getOrdersHitMapAsync(latitude,longitude).await()
        })
    }

    suspend fun getPolygonsGeometryAsync(): Any {
        return callApi(call = {
            ApiManager().networkInterface.getPolygonsGeometryAsync().await()
        })
    }

    suspend fun getGeneralConfiguration(): Any {
        return callApi(call = {
            ApiManager().networkInterface.getGeneralConfigurationAsync().await()
        })
    }


}