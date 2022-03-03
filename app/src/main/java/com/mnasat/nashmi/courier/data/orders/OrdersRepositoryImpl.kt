package com.mnasat.nashmi.courier.data.orders

import base.shgardi.basestructure.data_layer.ErrorString
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.data.orders.order_history.OrderHistoryApiModel
import com.mnasat.nashmi.courier.domain.models.responses.OrderDetailsResponse
import kotlinx.coroutines.Deferred
import retrofit2.Response

class OrdersRepositoryImpl(private val datasource: OrdersRemoteDataSource) : OrdersRepository {


    override fun getOrderDetailsAsync(orderId: String): Deferred<Response<OrderDetailsResponse?>> {
        TODO("Not yet implemented")
    }

    override suspend fun getOrdersHistory(
        PageIndex: Int,
        PageSize: Int
    ): Resource<List<OrderHistoryApiModel>> {
        return datasource.getOrderHistory(PageIndex, PageSize).let {
            Resource(
                status = it.status,
                data = it.data?.response?.orderItems,
                dataLayerError = it.dataLayerError ?: ErrorString("")
            )

        }
    }


}