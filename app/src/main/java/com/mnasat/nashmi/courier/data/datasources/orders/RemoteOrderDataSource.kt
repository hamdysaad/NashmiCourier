package com.mnasat.nashmi.courier.data.datasources.orders

import base.shgardi.basestructure.data_layer.DataLayerError
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.data.models.responses.HistoryOrderDetails
import com.mnasat.nashmi.courier.data.remote.ApiServices
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class RemoteOrderDataSource(
    private val api: ApiServices,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : OrderDataSource {


    //TODO to use api call handler developed by Hamdy
    override suspend fun getHistoryOrderDetails(orderId: String): Flow<Resource<HistoryOrderDetails>> {
        return flow {
            val result = api.getOrderHistoryDetails(orderId)
            if (result.isSuccessful && result.body()?.response != null) {
                emit(Resource.success(result.body()?.response))
            } else {
                emit(Resource.error(dataLayerError = DataLayerError.createFromErrorBody(result.errorBody())))
            }
        }.flowOn(dispatcher)
    }


}