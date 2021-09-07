package com.mnasat.nashmi.courier.data.source.repositries

import androidx.lifecycle.LiveData
import base.shgardi.basestructure.data_layer.ApiResponse
import base.shgardi.basestructure.data_layer.ContextProviders
import base.shgardi.basestructure.data_layer.NetworkBoundResource
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.data.remote.APICallResult
import com.mnasat.nashmi.courier.data.remote.ApiManager
import com.mnasat.nashmi.courier.data.remote.BaseRepository
import com.mnasat.nashmi.courier.data.remote.toErrorMessage
import com.mnasat.nashmi.courier.domain.models.requests.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.domain.models.responses.GetNewRunningOrdersResponse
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
            ApiManager().networkInterface.isDriverActiveAsync().await()
        })
    }




     fun getNewRunningOrdersLD(): LiveData<Resource<GetNewRunningOrdersResponse?>> {


         return  object : NetworkBoundResource<GetNewRunningOrdersResponse? , GetNewRunningOrdersResponse?>(contextProviders){
             override fun createCall(): LiveData<ApiResponse<GetNewRunningOrdersResponse?>> {
                 return  ApiManager().networkInterface.getNewRunningOrdersLD()

             }

             override fun getResult(): GetNewRunningOrdersResponse? {
                 return  itemsData
             }

             override fun saveCallResult(item: GetNewRunningOrdersResponse?) {
                itemsData = item
             }
         }.asLiveData()
    }


    suspend fun getNewRunningOrders(): Any {
        return callApi(call = {
            ApiManager().networkInterface.getNewRunningOrdersAsync().await()
        })
    }

    suspend fun getNewRunningOrdersCount(): Int {

        return when (val response = callApi(call = { ApiManager().networkInterface.getNewRunningOrdersAsync().await() })) {

           is APICallResult.Success<*> -> {

                val data = response.data
                if( data is GetNewRunningOrdersResponse){
                    data.response?.size ?: 0
                }
                else
                    0
            }

            else -> 0
        }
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