package com.mnasat.nashmi.courier.domain.repositries

import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.data.datasource.remote.citc.CitcDriverDataSource
import com.mnasat.nashmi.courier.domain.models.responses.CitcDriverResponse
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

class CitcDriverRepositoryImp(
    private val citcDriverDataSource: CitcDriverDataSource,
    private val dispatcher: CoroutineDispatcher
): CitcDriverRepository {
    override suspend fun getCitcDriverStatus(id: String): Resource<CitcDriverResponse> {
        return withContext(dispatcher) {
            citcDriverDataSource.getCitcDriverStatus(id).map { it!! }
        }
    }
}