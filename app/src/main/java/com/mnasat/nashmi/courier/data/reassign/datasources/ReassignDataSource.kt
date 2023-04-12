package com.mnasat.nashmi.courier.data.reassign.datasources

import com.mnasat.nashmi.courier.data.reassign.models.CheckReassignResponse
import com.mnasat.nashmi.courier.data.reassign.models.CreateReassignResponse
import com.mnasat.nashmi.courier.data.reassign.models.DriverGeneralReasonsResponse
import com.mnasat.nashmi.courier.data.reassign.models.ReassignBody
import com.shgardi.network.NetworkResource

interface ReassignDataSource {

    suspend fun getDriverGeneralReasons(): NetworkResource<DriverGeneralReasonsResponse?>

    suspend fun checkDriverReassign(orderId: String?): NetworkResource<CheckReassignResponse?>

    suspend fun createReassignRequest(reassignBody: ReassignBody): NetworkResource<CreateReassignResponse?>
}