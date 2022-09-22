package com.mnasat.nashmi.courier.data.repositories.repositries

import base.shgardi.basestructure.App
import base.shgardi.basestructure.app_base.auth.ShgardiAuthenticate
import base.shgardi.basestructure.data_layer.BaseRepository
import base.shgardi.basestructure.domain.usecaes.authentication.RefreshTokenUseCase
import com.mnasat.nashmi.courier.data.remote.ApiServices
import javax.inject.Inject

class HomeRepo @Inject constructor(
    refreshTokenUseCase: RefreshTokenUseCase,
    authenticate: ShgardiAuthenticate,
    app: App,
    val apiServices: ApiServices
) : BaseRepository(refreshTokenUseCase, authenticate, app)  {




    suspend fun getPolygonsGeometryAsync(): Any {
        return callApi(call = {
            apiServices.getPolygonsGeometryAsync().await()
        })
    }

    suspend fun getGeneralConfiguration(): Any {
        return callApi(call = {
            apiServices.getGeneralConfigurationAsync().await()
        })
    }


}