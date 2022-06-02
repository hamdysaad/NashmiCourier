package com.mnasat.nashmi.courier.data.repositories.repositries

import base.shgardi.basestructure.data_layer.BaseRepository
import com.mnasat.nashmi.courier.data.remote.ApiManager

class HomeRepo : BaseRepository() {




    suspend fun getPolygonsGeometryAsync(): Any {
        return callApi(call = {
            ApiManager().networkInterface.getPolygonsGeometryAsync().await()
        })
    }

    suspend fun getGeneralConfiguration(): Any {
        return callApi(call = {
            ApiManager().networkInterface.getGeneralConfigurationAsync().await()
        })
    }


}