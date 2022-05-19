package com.mnasat.nashmi.courier.data.repositories.repositries


import base.shgardi.basestructure.app_base.auth.Auth
import com.mnasat.nashmi.courier.data.remote.ApiManager
import com.mnasat.nashmi.courier.domain.models.responses.BaseResponse
import com.mnasat.nashmi.courier.domain.models.responses.LoginResponse
import kotlinx.coroutines.Deferred
import org.koin.core.KoinComponent
import org.koin.core.inject


class SplashScreenRepository : KoinComponent {

    val auth : Auth by inject()

    private var repository: SplashScreenRepository? = null

    // use singleton design pattern to create single instance of SplashScreenRepository for the app
    val instance: SplashScreenRepository?
        get() {
            if (repository == null) {
                repository = SplashScreenRepository()
            }
            return repository
        }



     fun getDriverActivationStateAsync() : Deferred<BaseResponse<LoginResponse>> {
        return  ApiManager().networkInterface.getDriverActivationStateAsync()
    }

}