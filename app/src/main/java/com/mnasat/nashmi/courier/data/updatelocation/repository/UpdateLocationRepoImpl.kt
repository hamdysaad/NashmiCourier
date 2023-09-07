package com.mnasat.nashmi.courier.data.updatelocation.repository

import com.mnasat.nashmi.courier.data.updatelocation.datasoures.UpdateLocationDataSource
import com.mnasat.nashmi.courier.data.updatelocation.models.UpdateLocationAPIModel
import com.shgardi.network.NetworkResource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

internal class UpdateLocationRepoImpl(
    private val dataSource: UpdateLocationDataSource,
    private val dispatcher: CoroutineDispatcher
) : UpdateLocationRepository {


    override suspend fun updateLocation(request: UpdateLocationAPIModel): NetworkResource<Unit> {
        return withContext(dispatcher) {
            dataSource.updateLocation(request).map {

            }
        }
    }
}