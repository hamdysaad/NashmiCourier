package com.mnasat.nashmi.courier.di.network

import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiEndpointInterface
import dagger.Component

@NetworkScope
@Component(modules = [(RetrofitModule::class)])
interface NetworkComponent {

    fun getApiManager() : ApiEndpointInterface
}