package com.mnasat.nashmi.courier.presentation.orderdetails

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mnasat.nashmi.courier.domain.models.responses.OrderDetailsResponse
import com.mnasat.nashmi.courier.domain.usecases.orders.DriverAcceptOrderUseCase
import com.mnasat.nashmi.courier.domain.usecases.orders.GetOrderDetails
import com.mnasat.nashmi.courier.domain.usecases.orders.OrdersQueue
import com.mnasat.nashmi.courier.domain.usecases.orders.RunningOrders
import com.mnasat.nashmi.courier.domain.usecases.orders.accept_order.AcceptOrderState
import com.mnasat.nashmi.courier.domain.usecases.orders.order_cancellation.OrderCancellation
import com.mnasat.nashmi.courier.domain.usecases.orders.order_cancellation.OrderCancellationStatus
import com.mnasat.nashmi.courier.domain.usecases.orders.socket.DriverAcceptedOrderSocketListener
import com.mnasat.nashmi.courier.presentation.models.CustomOrderItemHandler
import com.mnasat.nashmi.courier.presentation.models.DeclineOrderModel
import com.mnasat.nashmi.courier.presentation.models.ItemDetailsModel
import com.mnasat.nashmi.courier.presentation.models.ItemModel
import com.mnasat.nashmi.courier.presentation.models.OrderItemModel
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.utiles.DECLINE_ORDER
import com.mnasat.nashmi.courier.presentation.utiles.OrderType
import com.mnasat.nashmi.courier.presentation.utiles.Parser
import com.mnasat.nashmi.courier.presentation.utiles.handleImageUrl
import com.shgardi.basecore.utils.SubjectObserver
import com.shgardi.network.DataLayerError
import com.shgardi.network.NetworkResource
import com.shgardi.network.deferred.CallDeferedDataLayer
import com.shgardi.socket.SocketMethodObserver
import com.shgardi.socket.SocketService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import retrofit2.Response
import shgardi.order.chat.group.domain.UnreadMessagesObserver
import timber.log.Timber
import javax.inject.Inject
import kotlin.collections.set

@HiltViewModel
class OrderDetailsViewModel @Inject constructor(
    val getOrderDetails: GetOrderDetails,
    private val driverAcceptOrderUseCase : DriverAcceptOrderUseCase,
    private val socketService: SocketService,
    private val runningOrders: RunningOrders,
    private val ordersQueue: OrdersQueue,
    private val orderCancellation: OrderCancellation,
    private val orderAcceptedOrderSocketListener: DriverAcceptedOrderSocketListener,
    private val unreadMessagesObserver: UnreadMessagesObserver,
    ) : ViewModel() {

    private var acceptOrderJop: Job? = null
    private var orderAcceptedObserver: SocketMethodObserver<String?>? = null
    private var orderId: String? = null
    private lateinit var orderCancellationObserver: SubjectObserver<OrderCancellationStatus?>
    val orderDetailsResult = MutableLiveData<NetworkResource<OrderModel>>()
    var orderDetails: OrderModel? = null

    private val _orderCancellationStatus = MutableStateFlow<OrderCancellationStatus?>(null)
    val orderCancellationStatus = _orderCancellationStatus.asStateFlow()


    private val _driverAcceptOrderState = MutableStateFlow<AcceptOrderState?>(null)
    val driverAcceptOrderState = _driverAcceptOrderState.asStateFlow()


    /*must be called in on create view*/
    fun initView(orderId: String?){
        initOrderCancellation()
        initOnDriverAcceptedOrder(orderId)
    }

    fun onDestroyView(){
        orderCancellation.unsubscribe(orderCancellationObserver)
        orderAcceptedOrderSocketListener.unsubscribe(orderAcceptedObserver)
    }


    private fun initOnDriverAcceptedOrder(orderId: String?) {
        _driverAcceptOrderState.value = null
        orderAcceptedObserver = SocketMethodObserver { orderId?.let { it1 -> onOrderAccepted(it1) } }
        orderAcceptedOrderSocketListener.subscribe(orderAcceptedObserver)
    }

    private fun onOrderAccepted(it: String) {
        Timber.e("onOrderAccepted id = $it")
        viewModelScope.launch {
            acceptOrderJop?.cancel()
            _driverAcceptOrderState.value = AcceptOrderState.AcceptOrderSuccess(it)
        }
    }

    private fun initOrderCancellation() {
        _orderCancellationStatus.value = null
        orderCancellationObserver = SubjectObserver {  onOrderCancelled(it) }
        orderCancellation.subscribe(orderCancellationObserver)
    }

    private fun onOrderCancelled(state : OrderCancellationStatus?) {
        val orderId = state?.orderId
       if(this.orderId == orderId){
           _orderCancellationStatus.value = state
       }
    }



    fun getOrderDetails(orderId: String) {
        this.orderId = orderId
        orderDetailsResult.postValue(NetworkResource.loading(null))
        object : CallDeferedDataLayer<OrderDetailsResponse?>() {
            override suspend fun fetchData(): Deferred<Response<OrderDetailsResponse?>> {
                val map = HashMap<String, Any>()
                map["orderId"] = orderId
                return getOrderDetails.invoke(orderId)
            }

            override fun onFetchSuccess(response: OrderDetailsResponse?) {
                val order = response?.response?.order
                orderDetails = order
                order?.orderPaymentInfo = order?.getOrderPaymentInfo(false)
                order?.let { initOrderItems(it) }
                orderDetailsResult.postValue(NetworkResource.success(data = order))
            }

            override fun onError(messageError: DataLayerError) {}

            override fun onFetchErrorFromBody(errorBody: String?): String? {
                // Log.d("errorBody", errorBody.toString())
                val infoObject = JSONObject(errorBody)
                val message = infoObject.getString("message")
                orderDetailsResult.postValue(NetworkResource.error(message))
                return super.onFetchErrorFromBody(errorBody)
            }
        }
        unReadMessageCount(orderId)
    }
    fun unReadMessageCount(orderId: String){
        viewModelScope.launch {
            unreadMessagesObserver.setFirstCounter(orderId)
        }
    }

    private fun initOrderItems(orderModel: OrderModel) {
        if (orderModel.items.isNullOrEmpty())
            return

        orderModel.extraItems = orderModel.items?.filter { it.isExtra == true }
        orderModel.items = orderModel.items?.filter { it.isExtra == false }

        orderModel.items?.forEach {
            it.itemDetailsModel = Parser.parseItemDetails(
                it.itemDetail
                    ?: ""
            )
        }

        if (orderModel.orderType == OrderType.FOOD.type)
            orderModel.orderItemWithAdditionsList = getCustomItems(orderModel.items)
    }

    /*ON DRIVER ACCEPT ORDER*/
    fun onAcceptOrder() {
        val coroutineContext = Dispatchers.Default
        acceptOrderJop = viewModelScope.launch(coroutineContext) {
            _driverAcceptOrderState.value = AcceptOrderState.Loading
            val acceptOrderState = driverAcceptOrderUseCase.invoke(orderDetails)
            delay(30 * 1000)
            _driverAcceptOrderState.value = acceptOrderState
        }
    }

    private fun getCustomItems(items: List<OrderItemModel>?): List<CustomOrderItemHandler> {
        val mainList = mutableListOf<CustomOrderItemHandler>()
        items?.forEach { item ->
            val itemsModel: ItemDetailsModel? = item.itemDetailsModel
            itemsModel ?: return emptyList()
            mainList.add(
                CustomOrderItemHandler(
                    additions = mergeAdditionsWithOptions(itemsModel) as MutableList<ItemModel>?,
                    removals = itemsModel.removes,
                    note = item.note,
                    itemName = itemsModel.info?.getName(),
                    quantity = item.quantity,
                    sandwichPrice = itemsModel.skus?.get(0)?.price,
                    totalPrice = itemsModel.price,
                    image = handleImageUrl(item.imageUrl),
                    sandSize = itemsModel.skus?.get(0)?.localizedName?.getName()
                )
            )
        }
        return mainList
    }

    private fun mergeAdditionsWithOptions(itemsModel: ItemDetailsModel?): List<ItemModel>? {
        val finalList = mutableListOf<ItemModel>()
        itemsModel?.additions?.let { finalList.addAll(it) }
        itemsModel?.options?.let { finalList.addAll(it) }
        return finalList
    }

    fun dismissOrder(orderId: String?) {
        viewModelScope.launch(Dispatchers.IO) {
            socketService.invoke(DECLINE_ORDER, DeclineOrderModel(orderId))
        }
    }

    fun refreshCurrentOrders() {
        ordersQueue.refresh()
        runningOrders.refresh()
    }
}