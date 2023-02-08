package com.mnasat.nashmi.courier.data.reassign.repository

import com.mnasat.nashmi.courier.data.reassign.models.CheckReassignResponse
import com.mnasat.nashmi.courier.data.reassign.models.CreateReassignResponse
import com.mnasat.nashmi.courier.data.reassign.models.DriverGeneralReasonsResponse
import com.mnasat.nashmi.courier.data.reassign.models.ReassignBody
import com.shgardi.network.NetworkResource

interface ReassignRepository {

    suspend fun getReassignGeneralReasons(): NetworkResource<List<DriverGeneralReasonsResponse.Reason>>

    suspend fun checkDriverReassign(orderId: String?): NetworkResource<CheckReassignResponse?>

    suspend fun createReassignRequest(reassignBody: ReassignBody): NetworkResource<CreateReassignResponse?>
}