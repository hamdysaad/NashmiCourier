package com.mnasat.nashmi.courier.repo.remote.retrofit.api

import com.mnasat.nashmi.courier.di.network.DaggerNetworkComponent
import com.mnasat.nashmi.courier.ui.activity.base.NashmiApplication.Companion.networkComponent


class ApiManager() {
    lateinit var networkInterface: ApiEndpointInterface

    init {
        init()
    }

    private fun init() {
        networkInterface = networkComponent.getApiManager()
    }

}