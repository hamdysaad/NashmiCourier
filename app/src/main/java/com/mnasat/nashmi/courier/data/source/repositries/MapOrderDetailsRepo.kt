package com.mnasat.nashmi.courier.data.source.repositries

import com.mnasat.nashmi.courier.data.remote.ApiManager
import com.mnasat.nashmi.courier.data.remote.BaseRepository

class MapOrderDetailsRepo : BaseRepository() {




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