package com.mnasat.nashmi.courier.data.datasource.remote.citc

import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.remoteDataLayerOf
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.domain.models.responses.CitcDriverResponse
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class CitcDriverDataSourceImp(
    private val api: ApiServices,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
): CitcDriverDataSource {
    override suspend fun getCitcDriverStatus(id: String): Resource<CitcDriverResponse?> {
        return withContext(dispatcher) {
            remoteDataLayerOf {
                api.getCitcDriverStatus(id)
            }.run()
        }
    }

}