package com.mnasat.nashmi.courier.data.source.repositries

import androidx.lifecycle.LiveData
import base.shgardi.basestructure.data_layer.ApiResponse
import base.shgardi.basestructure.data_layer.ContextProviders
import base.shgardi.basestructure.data_layer.NetworkBoundResource
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.model.drivier_status.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.model.newRunningOrders.NewRunningOrdersResponse
import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.repo.BaseRepository
import org.koin.core.KoinComponent
import org.koin.core.inject

class MainFragmentRepo : BaseRepository() , KoinComponent{

    val contextProviders : ContextProviders by inject()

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


     fun getNewRunningOrdersLD(): LiveData<Resource<NewRunningOrdersResponse?>> {


         return  object : NetworkBoundResource<NewRunningOrdersResponse? , NewRunningOrdersResponse?>(contextProviders){
             override fun createCall(): LiveData<ApiResponse<NewRunningOrdersResponse?>> {
                 return  ApiManager().networkInterface.getNewRunningOrdersLD()

             }

             override fun getResult(): NewRunningOrdersResponse? {
                 return  itemsData
             }

             override fun saveCallResult(item: NewRunningOrdersResponse?) {
                itemsData = item
             }


         }.asLiveData()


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