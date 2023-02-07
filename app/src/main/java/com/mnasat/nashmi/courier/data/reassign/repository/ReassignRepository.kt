package com.mnasat.nashmi.courier.data.reassign.repository

import com.mnasat.nashmi.courier.data.reassign.models.CheckReassignResponse
import com.mnasat.nashmi.courier.data.reassign.models.DriverGeneralReasonsResponse
import com.shgardi.network.NetworkResource

interface ReassignRepository {

    suspend fun getReassignGeneralReasons(): NetworkResource<List<DriverGeneralReasonsResponse.Reason>>

    suspend fun checkDriverReassign(): NetworkResource<CheckReassignResponse?>
}