package com.mnasat.nashmi.courier.revamp.home.main

import com.mnasat.nashmi.courier.model.drivier_status.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.repo.BaseRepository

class MainFragmentRepo : BaseRepository() {

    suspend fun getDriverStatus(): Any {
        return callApi(call = {
            ApiManager().networkInterface.getDriverStatusAsync().await()
        })
    }
    suspend fun isDriverActive(): Any {
        return callApi(call = {
            ApiManager().networkInterface.isDriverActive().await()
        })
    }


    suspend fun getRunningOrders(): Any {
        return callApi(call = {
            ApiManager().networkInterface.getRunningOrdersAsync().await()
        })
    }
    suspend fun getNewRunningOrders(): Any {
        return callApi(call = {
            ApiManager().networkInterface.getNewRunningOrders().await()
        })
    }
    suspend fun changeDriverStatus(request: ChangeDriverStatusModel): Any {
        return callApi(call = {
            ApiManager().networkInterface.postDriverStatusAsync(request).await()
        })
    }

    suspend fun getHeatPoint(latitude: Double, longitude: Double): Any {
        return callApi(call = {
            ApiManager().networkInterface.getOrdersHitMapAsync(latitude, longitude).await()
        })
    }

    suspend fun getOrderQueue(latitude: Double? = null, longitude: Double? = null, highestPrice: Boolean = false): Any {
        return callApi(call = {
            ApiManager().networkInterface.getOrderQueueAsync(latitude, longitude, highestPrice).await()
        })
    }
}