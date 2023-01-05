package com.mnasat.nashmi.courier.data.repositories.repositries

import base.shgardi.basestructure.app_base.auth.ShgardiAuthenticate
import base.shgardi.basestructure.data_layer.BaseRepository
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.shgardi.basecore.App
import javax.inject.Inject

class HomeRepo @Inject constructor(
    authenticate: ShgardiAuthenticate, app: App, val apiServices: ApiServices
) : BaseRepository(authenticate, app) {

    suspend fun getGeneralConfiguration(): Any {
        return callApi(call = {
            apiServices.getGeneralConfigurationAsync().await()
        })
    }


}