package com.mnasat.nashmi.courier.data.datasource.remote.orders

import com.mnasat.nashmi.courier.data.datasource.remote.orders.order_history.OrderHistoryDTO
import com.mnasat.nashmi.courier.data.datasource.remote.orders.order_history_details.OrderHistoryDetailsDTO
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.domain.models.responses.OrderDetailsResponse
import com.shgardi.network.DataLayerFactory
import com.shgardi.network.ErrorString
import com.shgardi.network.NetworkResource
import com.shgardi.network.remoteDataLayerOf
import kotlinx.coroutines.Deferred
import retrofit2.Response
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

class OrdersRemoteDataSource @Inject constructor(private val apiServices: ApiServices) {

    fun getRunningOrderDetails(orderId: String): Deferred<Response<OrderDetailsResponse?>> {
        val map = HashMap<String, Any>()
        map["orderId"] = orderId
        return apiServices.getOrderDetailsCallAsync(map)
    }

    suspend fun getHistoryOrderDetails(orderId: String): NetworkResource<OrderHistoryDetailsDTO?> =
        remoteDataLayerOf {
            apiServices.getOrderHistoryDetails(orderId)
        }.run()


    suspend fun getOrderHistory(pageIndex: Int, pageSize: Int): NetworkResource<OrderHistoryDTO?> {
        return suspendCoroutine { continuation ->
            DataLayerFactory.withDeferred {
                apiServices.getMyOrdersPagined(pageIndex, pageSize, true)
            }.addOnSuccess {
                continuation.resume(NetworkResource.success(it))
            }.addOnError {
                continuation.resume(NetworkResource.error(it ?: ErrorString(null)))
            }.run()

        }

    }
}