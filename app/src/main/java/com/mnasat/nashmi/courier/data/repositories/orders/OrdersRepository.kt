package com.mnasat.nashmi.courier.data.repositories.orders

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.shgardi.network.NetworkResource
import com.mnasat.nashmi.courier.data.datasource.remote.orders.order_history_details.HistoryOrderDetails
import com.mnasat.nashmi.courier.data.datasource.remote.orders.order_history.OrderHistoryApiModel
import com.mnasat.nashmi.courier.data.models.responses.CourierWaitingTimeResponse
import com.mnasat.nashmi.courier.domain.models.requests.*
import com.mnasat.nashmi.courier.domain.models.responses.AcceptOrderModel
import com.mnasat.nashmi.courier.domain.models.responses.GetRunningOrdersResponse
import com.mnasat.nashmi.courier.domain.models.responses.OrderDetailsResponse
import com.mnasat.nashmi.courier.domain.models.responses.OrderQueueResponse
import com.mnasat.nashmi.courier.presentation.models.*
import com.mnasat.nashmi.courier.presentation.utiles.ACCEPT_ORDER_FROM_LIST_QUEUE
import com.mnasat.nashmi.courier.presentation.utiles.ISSUE_INVOICE
import com.mnasat.nashmi.courier.presentation.utiles.OrdersFilter
import com.mnasat.nashmi.courier.presentation.utiles.UPDATE_ORDER_STATE
import com.shgardi.network.AppBaseResponse
import com.shgardi.network.remoteDataLayerOf
import com.shgardi.socket.SocketResource
import com.shgardi.socket.SocketStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import retrofit2.Response
import shgardi.order.chat.group.utils.fromChatToNetworkResource
import kotlin.coroutines.CoroutineContext

interface OrdersRepository {
     fun getOrderDetailsAsync(orderId: String): Deferred<Response<OrderDetailsResponse?>>
    suspend fun getOrdersHistory(PageIndex: Int, PageSize: Int): NetworkResource<List<OrderHistoryApiModel>>
    suspend fun getHistoryOrderDetails(orderId: String): NetworkResource<HistoryOrderDetails?>
    suspend fun getRunningOrders(): NetworkResource<GetRunningOrdersResponse?>
    suspend fun getOrderQueue(request: OrderQueueRequest): NetworkResource<OrderQueueResponse?>
    suspend fun acceptOrderSocket(orderId: String  , coroutineContext: CoroutineContext = Dispatchers.Default) : SocketResource<String>
    fun invokeOrderUpdateStatus(updateOrderStatusModel: UpdateOrderStatusModel): LiveData<NetworkResource<OrderModel?>>
     fun invokeSendIssueInvoice(it: IssueInvoiceModel): LiveData<NetworkResource<Boolean?>>
    suspend fun getOrderDetails(orderId: String?) : NetworkResource<OrderModel?>
    suspend fun cancelOrderBySocket(cancelOrderModel: CancelOrderModel, coroutineContext: CoroutineContext = Dispatchers.Default) : SocketResource<CancelOrderModel>
    fun showPartnerConfirmedMode(it: ShowPartnerConfirmedModel, callback: ((NetworkResource<Boolean?>) -> Unit)? = null)
    fun invokeOrderUpdateStatus(updateOrderStatusModel: UpdateOrderStatusModel, callback: ((NetworkResource<String?>) -> Unit)? = null)
    fun showUserConfirmedMode(it: ShowUserConfirmedModel, callback: ((NetworkResource<Boolean?>) -> Unit)? = null)
    fun getCancelReasons(orderType: Int, orderStatues: Int, callback: ((NetworkResource<MutableList<OrderCancelReason>>) -> Unit)? = null)
    suspend fun askUserToPayOrder(orderId: String): NetworkResource<Boolean?>
    suspend fun createOrderCourierWaitingTime(createOrderCourierWaitingTimeRequestBody: CreateOrderCourierWaitingTimeRequestBody): NetworkResource<AppBaseResponse?>
    suspend fun getCourierWaitingTime(): NetworkResource<CourierWaitingTimeResponse?>
}