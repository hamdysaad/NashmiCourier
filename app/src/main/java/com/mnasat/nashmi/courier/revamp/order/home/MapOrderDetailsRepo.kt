package com.mnasat.nashmi.courier.revamp.order.home

import com.mnasat.nashmi.courier.repo.remote.retrofit.api.ApiManager
import com.mnasat.nashmi.courier.repo.repo.BaseRepository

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