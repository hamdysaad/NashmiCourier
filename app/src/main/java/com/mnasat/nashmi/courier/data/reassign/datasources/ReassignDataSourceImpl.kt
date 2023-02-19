package com.mnasat.nashmi.courier.data.reassign.datasources

import com.mnasat.nashmi.courier.data.reassign.models.CheckReassignResponse
import com.mnasat.nashmi.courier.data.reassign.models.CreateReassignResponse
import com.mnasat.nashmi.courier.data.reassign.models.DriverGeneralReasonsResponse
import com.mnasat.nashmi.courier.data.reassign.models.ReassignBody
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.shgardi.network.NetworkResource
import com.shgardi.network.remoteDataLayerOf
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

internal class ReassignDataSourceImpl(
    private val apiServices: ApiServices, private val dispatcher: CoroutineDispatcher
) : ReassignDataSource {

    override suspend fun getDriverGeneralReasons(): NetworkResource<DriverGeneralReasonsResponse?> {
        return withContext(dispatcher) {
            remoteDataLayerOf {
                apiServices.getDriverReassignReasons()
            }.run()
        }
    }

    override suspend fun checkDriverReassign(orderId: String?): NetworkResource<CheckReassignResponse?> {
        return withContext(dispatcher) {
            remoteDataLayerOf {
                apiServices.checkReAssignDriver(orderId)
            }.run()
        }
    }

    override suspend fun createReassignRequest(reassignBody: ReassignBody): NetworkResource<CreateReassignResponse?> {
        return withContext(dispatcher) {
            remoteDataLayerOf {
                apiServices.createReassignRequest(reassignBody)
            }.run()
        }
    }
}