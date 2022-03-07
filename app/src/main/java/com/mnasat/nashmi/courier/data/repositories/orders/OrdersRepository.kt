package com.mnasat.nashmi.courier.data.repositories.orders

import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.data.models.responses.HistoryOrderDetails
import kotlinx.coroutines.flow.Flow

interface OrdersRepository {

    suspend fun getHistoryOrderDetails(orderId: String): Flow<Resource<HistoryOrderDetails>>
}