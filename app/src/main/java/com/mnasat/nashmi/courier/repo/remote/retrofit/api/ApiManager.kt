package com.mnasat.nashmi.courier.repo.remote.retrofit.api

import com.mnasat.nashmi.courier.di.network.DaggerNetworkComponent
import com.mnasat.nashmi.courier.di.network.NetworkComponent


class ApiManager() {
    lateinit var networkInterface: ApiEndpointInterface
    lateinit var networkComponent: NetworkComponent

    init {
        init()
    }

    private fun init() {
        networkComponent = DaggerNetworkComponent.builder().build()
        networkInterface = networkComponent.getApiManager()
    }

}