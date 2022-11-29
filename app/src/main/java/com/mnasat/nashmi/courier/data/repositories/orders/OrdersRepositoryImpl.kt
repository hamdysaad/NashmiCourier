package com.mnasat.nashmi.courier.data.repositories.orders

import com.mnasat.nashmi.courier.data.datasource.remote.orders.OrdersRemoteDataSource
import com.mnasat.nashmi.courier.data.datasource.remote.orders.order_history.OrderHistoryApiModel
import com.mnasat.nashmi.courier.data.datasource.remote.orders.order_history_details.HistoryOrderDetails
import com.mnasat.nashmi.courier.domain.models.responses.OrderDetailsResponse
import com.shgardi.network.ErrorString
import com.shgardi.network.NetworkResource
import kotlinx.coroutines.Deferred
import retrofit2.Response
import javax.inject.Inject

class OrdersRepositoryImpl @Inject constructor(
    private val dataSource: OrdersRemoteDataSource
) : OrdersRepository {

    override fun getOrderDetailsAsync(orderId: String): Deferred<Response<OrderDetailsResponse?>> {
        return dataSource.getOrderDetailsAsync(orderId)
    }

    override suspend fun getOrdersHistory(
        PageIndex: Int, PageSize: Int
    ): NetworkResource<List<OrderHistoryApiModel>> {
        return dataSource.getOrderHistory(PageIndex, PageSize).let {
            NetworkResource(
                status = it.status,
                data = it.data?.response?.orderItems,
                dataLayerError = it.dataLayerError ?: ErrorString("")
            )
        }
    }

    override suspend fun getHistoryOrderDetails(orderId: String): NetworkResource<HistoryOrderDetails?> {
        return dataSource.getHistoryOrderDetails(orderId).map { it?.response }
    }


}