package com.mnasat.nashmi.courier.data.orders

import base.shgardi.basestructure.data_layer.DataLayerFactory
import base.shgardi.basestructure.data_layer.ErrorString
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.data.orders.order_history.OrderHistoryDTO
import com.mnasat.nashmi.courier.data.remote.ApiServices
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

class OrdersRemoteDataSource(private val apiServices: ApiServices) {


    suspend fun getOrderHistory(pageIndex : Int , pageSize : Int) : Resource<OrderHistoryDTO?>{
        return suspendCoroutine { continuation ->

            DataLayerFactory.withDeferred {
                apiServices.getMyOrdersPagined(pageIndex, pageSize , true)
            }.addOnSuccess {
                continuation.resume(Resource.success(it))
            }.addOnError {
                continuation.resume(Resource.error(it ?: ErrorString(null)))
            }.run()

        }

    }
}