package com.mnasat.nashmi.courier.revamp.order


import base.shgardi.basestructure.data_layer.ContextProviders
import com.mnasat.nashmi.courier.revamp.base_integration.data.ApiService

class OrderRepo(
        val apiService: ApiService,
        val contextProviders: ContextProviders,
        val orderPref: OrderPref) {


    //This Repo is responsible for any operation for order related to api or caching


}