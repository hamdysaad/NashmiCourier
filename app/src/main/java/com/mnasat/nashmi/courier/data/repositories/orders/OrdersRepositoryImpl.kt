package com.mnasat.nashmi.courier.data.repositories.orders

import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.data.datasources.orders.OrderDataSource
import com.mnasat.nashmi.courier.data.datasources.orders.RemoteOrderDataSource
import com.mnasat.nashmi.courier.data.models.responses.HistoryOrderDetails
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn

class OrdersRepositoryImpl(
    private val remoteOrderDataSource: OrderDataSource,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
): OrdersRepository {


    override suspend fun getHistoryOrderDetails(orderId: String): Flow<Resource<HistoryOrderDetails>> {
        return remoteOrderDataSource.getHistoryOrderDetails(orderId).flowOn(dispatcher)
    }


}