package com.mnasat.nashmi.courier.data.remote.repositries

import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.domain.models.responses.OrderDetailsResponse
import com.mnasat.nashmi.courier.domain.repositries.OrderRepository
import kotlinx.coroutines.Deferred
import retrofit2.Response


class OrdersDataRepository(val apiService: ApiServices) : OrderRepository {

    override fun getOrderDetailsAsync(orderId: String): Deferred<Response<OrderDetailsResponse?>> {
        val map = HashMap<String, Any>()
        map["orderId"] = orderId
        return apiService.getOrderDetailsCallAsync(map)


//        object : CallDeferedDataLayer<OrderDetailsResponse?>() {
//            override fun fetchData(): Deferred<Response<OrderDetailsResponse?>> {
//                val map = HashMap<String, Any>()
//                map["orderId"] = orderId
//                return apiService.getOrderDetailsCallAsync(map)
//            }
//
//            override fun onFetchSuccess(response: OrderDetailsResponse?) {
//                callback(Resource.success(data = response))
//            }
//            override fun onError(messageError: DataLayerError?) {
//                Log.d("dfa", messageError.toString())
//                callback(messageError?.let { Resource.error(it) })
//            }
//        }
    }

}
