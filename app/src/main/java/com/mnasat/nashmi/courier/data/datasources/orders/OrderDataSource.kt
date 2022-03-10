package com.mnasat.nashmi.courier.data.datasources.orders

import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.data.models.responses.HistoryOrderDetails
import kotlinx.coroutines.flow.Flow

interface OrderDataSource {

    suspend fun getHistoryOrderDetails(orderId: String): Flow<Resource<HistoryOrderDetails>>
}