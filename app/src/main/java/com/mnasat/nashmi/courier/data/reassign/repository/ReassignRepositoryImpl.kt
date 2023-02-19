package com.mnasat.nashmi.courier.data.reassign.repository

import com.mnasat.nashmi.courier.data.reassign.datasources.ReassignDataSource
import com.mnasat.nashmi.courier.data.reassign.models.CheckReassignResponse
import com.mnasat.nashmi.courier.data.reassign.models.CreateReassignResponse
import com.mnasat.nashmi.courier.data.reassign.models.DriverGeneralReasonsResponse
import com.mnasat.nashmi.courier.data.reassign.models.ReassignBody
import com.shgardi.network.NetworkResource
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

internal class ReassignRepositoryImpl(
    private val datasource: ReassignDataSource, private val dispatcher: CoroutineDispatcher
) : ReassignRepository {

    override suspend fun getReassignGeneralReasons(): NetworkResource<List<DriverGeneralReasonsResponse.Reason>> {
        return withContext(dispatcher) {
            datasource.getDriverGeneralReasons().map {
                it!!.response
            }
        }
    }

    override suspend fun checkDriverReassign(orderId: String?): NetworkResource<CheckReassignResponse?> {
        return withContext(dispatcher) {
            datasource.checkDriverReassign(orderId)
        }
    }


    override suspend fun createReassignRequest(reassignBody: ReassignBody): NetworkResource<CreateReassignResponse?> {
        return withContext(dispatcher) {
            datasource.createReassignRequest(reassignBody)
        }
    }

}