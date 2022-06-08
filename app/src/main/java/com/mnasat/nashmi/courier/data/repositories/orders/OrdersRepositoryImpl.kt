package com.mnasat.nashmi.courier.data.repositories.orders

import base.shgardi.basestructure.data_layer.ErrorString
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.data.datasource.remote.orders.OrdersRemoteDataSource
import com.mnasat.nashmi.courier.data.datasource.remote.orders.order_history_details.HistoryOrderDetails
import com.mnasat.nashmi.courier.data.datasource.remote.orders.order_history.OrderHistoryApiModel
import com.mnasat.nashmi.courier.domain.models.responses.OrderDetailsResponse
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import retrofit2.Response
import javax.inject.Inject

class OrdersRepositoryImpl @Inject constructor(
    private val dataSource : OrdersRemoteDataSource
): OrdersRepository {

    override fun getOrderDetailsAsync(orderId: String): Deferred<Response<OrderDetailsResponse?>> {
        return dataSource.getOrderDetailsAsync(orderId)
    }

    override suspend fun getOrdersHistory(
        PageIndex: Int,
        PageSize: Int
    ): Resource<List<OrderHistoryApiModel>> {
        return dataSource.getOrderHistory(PageIndex, PageSize).let {
            Resource(
                status = it.status,
                data = it.data?.response?.orderItems,
                dataLayerError = it.dataLayerError ?: ErrorString("")
            )
        }
    }

    override suspend fun getHistoryOrderDetails(orderId: String): Resource<HistoryOrderDetails?> {
        return dataSource.getHistoryOrderDetails(orderId).map { it?.response }
    }


}