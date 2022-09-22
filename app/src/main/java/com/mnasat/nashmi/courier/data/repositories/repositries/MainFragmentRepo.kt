package com.mnasat.nashmi.courier.data.repositories.repositries

import base.shgardi.basestructure.App
import base.shgardi.basestructure.app_base.auth.ShgardiAuthenticate
import base.shgardi.basestructure.data_layer.BaseRepository
import base.shgardi.basestructure.domain.usecaes.authentication.RefreshTokenUseCase
import com.mnasat.nashmi.courier.data.remote.ApiServices
import dagger.Reusable
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MainFragmentRepo @Inject constructor(
    refreshTokenUseCase: RefreshTokenUseCase,
    authenticate: ShgardiAuthenticate,
    app: App,
    private val apiService: ApiServices
) : BaseRepository(refreshTokenUseCase, authenticate, app) {


    suspend fun getDriverStatus(): Any {
        return callApi(call = {
            apiService.getDriverStatusAsync().await()
        })
    }

    suspend fun getNewRunningOrders(): Any {
        return callApi(call = {
            apiService.getNewRunningOrdersAsync().await()
        })
    }

    suspend fun getHeatPoint(latitude: Double, longitude: Double): Any {
        return callApi(call = {
            apiService.getOrdersHitMapAsync(latitude, longitude).await()
        })
    }


}