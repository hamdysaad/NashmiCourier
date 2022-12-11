package com.mnasat.nashmi.courier.data.repositories.orders

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.mnasat.nashmi.courier.data.datasource.remote.orders.OrdersRemoteDataSource
import com.mnasat.nashmi.courier.data.datasource.remote.orders.order_history.OrderHistoryApiModel
import com.mnasat.nashmi.courier.data.datasource.remote.orders.order_history_details.HistoryOrderDetails
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.domain.models.requests.*
import com.mnasat.nashmi.courier.domain.models.responses.*
import com.mnasat.nashmi.courier.presentation.models.*
import com.mnasat.nashmi.courier.presentation.utiles.*
import com.shgardi.network.*
import com.shgardi.network.deferred.CallDeferedDataLayer
import com.shgardi.socket.SocketService
import com.shgardi.socket.SocketStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import retrofit2.Response
import shgardi.order.chat.group.utils.fromChatToNetworkResource
import timber.log.Timber
import javax.inject.Inject

class OrdersRepositoryImpl @Inject constructor(
    private val dataSource: OrdersRemoteDataSource,
    private val apiService: ApiServices,
    private val socketService: SocketService
) : OrdersRepository {

    override  suspend fun getOrderDetailsAsync(orderId: String): Deferred<Response<OrderDetailsResponse?>> {
        return dataSource.getRunningOrderDetails(orderId)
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

    override suspend fun getRunningOrders(): NetworkResource<GetRunningOrdersResponse?> {
        return remoteDataLayerOf {
            apiService.getRunningOrders()
        }.run()

    }

    override suspend fun getOrderQueue(request: OrderQueueRequest): NetworkResource<OrderQueueResponse?> {
        return remoteDataLayerOf {
            val map = LinkedHashMap<String, Any>()
            map["Location.Latitude"] = request.shgardiLatLng?.latitude ?: 0.0
            map["Location.Longitude"] = request.shgardiLatLng?.longitude ?: 0.0
            map["HighestPrice"] = (request.filter == OrdersFilter.HIGHEST_PRICE)
            apiService.getOrderQueue(map)
        }.run()
    }

    override suspend fun acceptOrderSocket(req: AcceptOrderSocketReq, onErrorCallBack: ((String?) -> Unit)) {
        CoroutineScope(Dispatchers.IO).launch {
            socketService.invoke(ACCEPT_ORDER_FROM_LIST_QUEUE, AcceptOrderModel().apply {
                orderId = req.orderModel.id
            }).let {
                if (it.status == SocketStatus.ERROR) onErrorCallBack.invoke(it.message)
            }
        }
    }

    override suspend fun invokeOrderUpdateStatus(updateOrderStatusModel: UpdateOrderStatusModel): LiveData<NetworkResource<OrderModel?>> {
        return MutableLiveData<NetworkResource<OrderModel?>>().apply {
            CoroutineScope(Dispatchers.IO).launch {
                postValue(
                    socketService.invoke(UPDATE_ORDER_STATE, updateOrderStatusModel).map { null }
                        .fromChatToNetworkResource()
                )
            }
        }
    }

    override suspend fun invokeSendIssueInvoice(it: IssueInvoiceModel): LiveData<NetworkResource<Boolean?>> {
        return MutableLiveData<NetworkResource<Boolean?>>().apply {
            CoroutineScope(Dispatchers.IO).launch {
                postValue(socketService.invoke(ISSUE_INVOICE, it).fromChatToNetworkResource())
            }
        }
    }



    override suspend fun getOrderDetails(orderId: String?): NetworkResource<OrderModel?> = remoteDataLayerOf{
        val map = HashMap<String, Any>()
        map["orderId"] = orderId.orEmpty()
        apiService.getRunningOrderDetails(map)
    }.run().map { it?.response?.order }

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
            callback?.invoke(
                socketService.invoke(ShowStorePickupConfirmed, it).fromChatToNetworkResource()
            )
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
                    .map { updateOrderStatusModel.orderId }.fromChatToNetworkResource()
            )
        }
    }

    override fun showUserConfirmedMode(
        it: ShowUserConfirmedModel,
        callback: ((NetworkResource<Boolean?>) -> Unit)?
    ) {

        CoroutineScope(Dispatchers.IO).launch {
            callback?.invoke(NetworkResource.loading(null))
            callback?.invoke(
                socketService.invoke(ShowUserConfirmed, it).fromChatToNetworkResource()
            )
        }

    }

    override suspend fun askUserToPayOrder(orderId: String): NetworkResource<Boolean> {
        return socketService.invoke(AskUserToPayOrder, AskUserToPayOrder(orderId))
            .fromChatToNetworkResource()
    }

    override fun getCancelReasons(
        orderType: Int, orderStatues: Int,
        callback: ((NetworkResource<MutableList<OrderCancelReason>>) -> Unit)?
    ) {
        callback?.invoke(NetworkResource.loading(null))
        object : CallDeferedDataLayer<CancellationReasonResponse>() {

            override fun fetchData(): Deferred<Response<CancellationReasonResponse>> {
                return apiService.getCancellationReasonAsync(orderType, orderStatues)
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
        remoteDataLayerOf { apiService.setOrderIsReady(setOrderIsReady) }.run()
}