package com.mnasat.nashmi.courier.revamp.order


import androidx.lifecycle.LiveData
import base.shgardi.basestructure.data_layer.ApiResponse
import base.shgardi.basestructure.data_layer.ContextProviders
import base.shgardi.basestructure.data_layer.NetworkBoundResource
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.revamp.base_integration.data.ApiService
import com.mnasat.nashmi.courier.revamp.home.order_panel.OrderQueueRequest
import com.mnasat.nashmi.courier.revamp.home.order_panel.OrderQueueResponse
import com.mnasat.nashmi.courier.revamp.home.order_panel.QueueItem
import com.mnasat.nashmi.courier.ui.multiple.bean.OrdersFilter

class OrderRepo(
        val apiService: ApiService,
        val contextProviders: ContextProviders,
        val orderPref: OrderPref) {

    fun callGerOrderDetails(it: String): LiveData<Resource<OrderModel?>> {

        val map = HashMap<String , Any>()

        map["orderId"] = it

        return object : NetworkBoundResource<OrderModel? , OrderDetailsRes?>(contextProviders){
            override fun createCall(): LiveData<ApiResponse<OrderDetailsRes?>> {
                return apiService.getOrderDetails(map)
            }

            override fun getResult(): OrderModel? = itemsData

            override fun saveCallResult(item: OrderDetailsRes?) {
                itemsData = item?.response?.order

                //cache orderDetails
            }
        }.asLiveData()
    }


    fun getOrderQueue(request  : OrderQueueRequest): LiveData<Resource<List<QueueItem?>?>> {

        val map = HashMap<String , Any>()

        map["Location.Latitude"] = request.latLng.latitude
        map["Location.Longitude"] = request.latLng.latitude
        map["highestPrice"] =  (request.filter == OrdersFilter.HIGHEST_PRICE)

        return object : NetworkBoundResource<List<QueueItem?>? , OrderQueueResponse?>(contextProviders){
            override fun createCall(): LiveData<ApiResponse<OrderQueueResponse?>> {
                return apiService.getOrderQueueAsync(map)
            }

            override fun getResult(): List<QueueItem?>? = itemsData

            override fun saveCallResult(item: OrderQueueResponse?) {
                itemsData = item?.response
            }
        }.asLiveData()

    }


    //This Repo is responsible for any operation for order related to api or caching


}