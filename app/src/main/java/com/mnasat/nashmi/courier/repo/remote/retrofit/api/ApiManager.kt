package com.mnasat.nashmi.courier.repo.remote.retrofit.api

import com.mnasat.nashmi.courier.data.remote.ApiEndpointInterface
import org.koin.core.KoinComponent
import org.koin.core.inject


class ApiManager() : KoinComponent {


    val networkInterface: ApiEndpointInterface by inject()

//    init {
//        init()
//    }
//
//    private fun init() {
//        networkInterface = networkComponent.getApiManager()
//    }

}