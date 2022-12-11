package com.mnasat.nashmi.courier.clean.data.repositories

import base.shgardi.basestructure.data_layer.*
import base.shgardi.basestructure.data_layer.remote.deferred.CallDeferedDataLayer
import base.shgardi.basestructure.socket.SocketService
import com.mnasat.nashmi.courier.clean.domain.repositories.OrderProcessRepo
import com.mnasat.nashmi.courier.data.models.responses.CourierWaitingTimeResponse
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.data.remote.configrations.AppBaseResponse
import com.mnasat.nashmi.courier.domain.models.requests.CancelOrderModel
import com.mnasat.nashmi.courier.domain.models.requests.CreateOrderCourierWaitingTimeRequestBody
import com.mnasat.nashmi.courier.domain.models.responses.CancellationReasonResponse
import com.mnasat.nashmi.courier.presentation.models.*
import com.mnasat.nashmi.courier.presentation.utiles.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import retrofit2.Response
import timber.log.Timber

class OrderProcessRepoImpl(
    val apiServices: ApiServices,
    val socketService: SocketService
) : OrderProcessRepo {

    override fun getOrderDetails(orderId: String?, callback: ((OrderModel?) -> Unit)?) {
        DataLayerFactory.withCall {
            val map = HashMap<String, Any>()

            map["orderId"] = orderId.orEmpty()
            apiServices.getOrderDetailsCall(map)
        }.addOnSuccess {
            callback?.invoke(it?.response?.order)
        }.addOnError {
            callback?.invoke(null)
        }.run()
    }

    override fun cancelOrderBySocket(
        it: CancelOrderModel,
        callback: ((Resource<Boolean?>) -> Unit)?
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            callback?.invoke(Resource.loading(null))
            socketService.invoke(DRIVER_CANCEL_ORDER, it)
            callback?.invoke(Resource.success(true))
        }
    }

    override fun showPartnerConfirmedMode(
        it: ShowPartnerConfirmedModel,
        callback: ((Resource<Boolean?>) -> Unit)?
    ) {
        Timber.e("showPartnerConfirmedMode()")
        CoroutineScope(Dispatchers.IO).launch {
            callback?.invoke(Resource.loading(null))
            callback?.invoke(socketService.invoke(ShowStorePickupConfirmed, it))
        }
    }

    override fun invokeOrderUpdateStatus(
        updateOrderStatusModel: UpdateOrderStatusModel,
        callback: ((Resource<String?>) -> Unit)?
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            callback?.invoke(Resource.loading(null))
            callback?.invoke(
                socketService.invoke(UPDATE_ORDER_STATE, updateOrderStatusModel)
                    .map { updateOrderStatusModel.orderId })
        }
    }

    override fun showUserConfirmedMode(
        it: ShowUserConfirmedModel,
        callback: ((Resource<Boolean?>) -> Unit)?
    ) {

        CoroutineScope(Dispatchers.IO).launch {
            callback?.invoke(Resource.loading(null))
            callback?.invoke(socketService.invoke(ShowUserConfirmed, it))
        }

    }

    override suspend fun askUserToPayOrder(orderId: String): Resource<Boolean> {
        return socketService.invoke(AskUserToPayOrder, AskUserToPayOrder(orderId))
    }

    override fun getCancelReasons(
        orderType: Int, orderStatues: Int,
        callback: ((Resource<MutableList<OrderCancelReason>>) -> Unit)?
    ) {
        callback?.invoke(Resource.loading(null))
        object : CallDeferedDataLayer<CancellationReasonResponse>() {

            override fun fetchData(): Deferred<Response<CancellationReasonResponse>> {
                return apiServices.getCancellationReasonAsync(orderType, orderStatues)
            }

            override fun onError(messageError: DataLayerError) {
                callback?.let { it(messageError?.let { Resource.error(it) }!!) }
            }

            override fun onFetchSuccess(response: CancellationReasonResponse?) {
                callback?.let { it(Resource.success(data = response?.response)) }
            }
        }
    }

    override suspend fun createOrderCourierWaitingTime(createOrderCourierWaitingTimeRequestBody: CreateOrderCourierWaitingTimeRequestBody): Resource<AppBaseResponse?> =
        remoteDataLayerOf { apiServices.createOrderCourierWaitingTime(createOrderCourierWaitingTimeRequestBody) }.run()

    override suspend fun getCourierWaitingTime(): Resource<CourierWaitingTimeResponse?> =
        remoteDataLayerOf { apiServices.getCourierWaitingTime() }.run()

}