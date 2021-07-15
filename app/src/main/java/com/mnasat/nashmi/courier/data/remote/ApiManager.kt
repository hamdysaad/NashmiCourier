package com.mnasat.nashmi.courier.data.remote

import org.koin.core.KoinComponent
import org.koin.core.inject


class ApiManager() : KoinComponent {


    val networkInterface: ApiServices by inject()

//    init {
//        init()
//    }
//
//    private fun init() {
//        networkInterface = networkComponent.getApiManager()
//    }

}