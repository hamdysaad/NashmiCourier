package com.mnasat.nashmi.courier.data.reassign.datasources

import com.mnasat.nashmi.courier.data.reassign.models.CheckReassignResponse
import com.mnasat.nashmi.courier.data.reassign.models.DriverGeneralReasonsResponse
import com.shgardi.network.NetworkResource

interface ReassignDataSource {

    suspend fun getDriverGeneralReasons(): NetworkResource<DriverGeneralReasonsResponse?>

    suspend fun checkDriverReassign(): NetworkResource<CheckReassignResponse?>
}