package com.mnasat.nashmi.courier.clean.data.repositories

import base.shgardi.basestructure.data_layer.*
import base.shgardi.basestructure.data_layer.remote.deferred.CallDeferedDataLayer
import base.shgardi.basestructure.socket.SocketService
import com.mnasat.nashmi.courier.clean.domain.repositories.OrderProcessRepo
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.domain.models.requests.CancelOrderModel
import com.mnasat.nashmi.courier.domain.models.requests.SetOrderIsReady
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
        callback: ((NetworkResource<Boolean?>) -> Unit)?
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            callback?.invoke(NetworkResource.loading(null))
            socketService.invoke(DRIVER_CANCEL_ORDER, it)
            callback?.invoke(NetworkResource.success(true))
        }
    }

    override fun showPartnerConfirmedMode(
        it: ShowPartnerConfirmedModel,
        callback: ((NetworkResource<Boolean?>) -> Unit)?
    ) {
        Timber.e("showPartnerConfirmedMode()")
        CoroutineScope(Dispatchers.IO).launch {
            callback?.invoke(NetworkResource.loading(null))
            callback?.invoke(socketService.invoke(ShowStorePickupConfirmed, it))
        }
    }

    override fun invokeOrderUpdateStatus(
        updateOrderStatusModel: UpdateOrderStatusModel,
        callback: ((NetworkResource<String?>) -> Unit)?
    ) {
        CoroutineScope(Dispatchers.IO).launch {
            callback?.invoke(NetworkResource.loading(null))
            callback?.invoke(
                socketService.invoke(UPDATE_ORDER_STATE, updateOrderStatusModel)
                    .map { updateOrderStatusModel.orderId })
        }
    }

    override fun showUserConfirmedMode(
        it: ShowUserConfirmedModel,
        callback: ((NetworkResource<Boolean?>) -> Unit)?
    ) {

        CoroutineScope(Dispatchers.IO).launch {
            callback?.invoke(NetworkResource.loading(null))
            callback?.invoke(socketService.invoke(ShowUserConfirmed, it))
        }

    }

    override suspend fun askUserToPayOrder(orderId: String):NetworkResource<Boolean> {
        return socketService.invoke(AskUserToPayOrder, AskUserToPayOrder(orderId))
    }

    override fun getCancelReasons(
        orderType: Int, orderStatues: Int,
        callback: ((NetworkResource<MutableList<OrderCancelReason>>) -> Unit)?
    ) {
        callback?.invoke(NetworkResource.loading(null))
        object : CallDeferedDataLayer<CancellationReasonResponse>() {

            override fun fetchData(): Deferred<Response<CancellationReasonResponse>> {
                return apiServices.getCancellationReasonAsync(orderType, orderStatues)
            }

            override fun onError(messageError: DataLayerError) {
                callback?.let { it(messageError?.let { NetworkResource.error(it) }!!) }
            }

            override fun onFetchSuccess(response: CancellationReasonResponse?) {
                callback?.let { it(NetworkResource.success(data = response?.response)) }
            }
        }
    }

    override suspend fun setOrderIsReady(setOrderIsReady: SetOrderIsReady): NetworkResource<AppBaseResponse?> =
        remoteDataLayerOf { apiServices.setOrderIsReady(setOrderIsReady) }.run()

}