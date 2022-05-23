package com.mnasat.nashmi.courier.data.repositories.repositries

import base.shgardi.basestructure.data_layer.ContextProviders
import com.mnasat.nashmi.courier.data.remote.ApiManager
import com.mnasat.nashmi.courier.data.remote.BaseRepository
import com.mnasat.nashmi.courier.domain.models.requests.ChangeDriverStatusModel
import org.koin.core.KoinComponent
import org.koin.core.inject
import javax.inject.Inject

class MainFragmentRepo @Inject constructor() : BaseRepository() , KoinComponent{

    val contextProviders : ContextProviders by inject()

    suspend fun getDriverStatus(): Any {
        return callApi(call = {
            ApiManager().networkInterface.getDriverStatusAsync().await()
        })
    }
    suspend fun isDriverActive(): Any {
        return callApi(call = {
            ApiManager().networkInterface.isDriverActiveAsync().await()
        })
    }

    suspend fun getNewRunningOrders(): Any {
        return callApi(call = {
            ApiManager().networkInterface.getNewRunningOrdersAsync().await()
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


}