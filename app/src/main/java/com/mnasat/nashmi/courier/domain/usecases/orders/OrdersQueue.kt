package com.mnasat.nashmi.courier.domain.usecases.orders

import androidx.lifecycle.Observer
import androidx.lifecycle.asLiveData
import base.shgardi.basestructure.gms_hms.ShgardiLatLng
import com.mnasat.nashmi.courier.domain.usecases.courierprofile.GetDriverStatusUseCase
import com.mnasat.nashmi.courier.domain.usecases.orders.order_cancellation.OrderCancellation
import com.mnasat.nashmi.courier.domain.usecases.orders.socket.*
import com.mnasat.nashmi.courier.presentation.home.orderpanel.OrderPanelListener
import com.mnasat.nashmi.courier.presentation.home.orderpanel.OrderPanelUiState
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.orders.OrderItemUiState
import com.mnasat.nashmi.courier.presentation.orders.orderpanel.OrderPanelEmptyUiState
import com.mnasat.nashmi.courier.presentation.orders.orderpanel.OrderPanelItemUiState
import com.mnasat.nashmi.courier.presentation.orders.orderpanel.OrderPanelNotConnectedUiState
import com.mnasat.nashmi.courier.presentation.utiles.OrdersFilter
import com.mnasat.nashmi.courier.presentation.updatelocation.UpdateDriverLocationSingle
import com.shgardi.network.NetworkResource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.CoroutineContext
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

@Singleton
class OrdersQueue @Inject constructor(
    private val getDriverStatusUseCase: GetDriverStatusUseCase,
    private val updateDriverLocationSingle: UpdateDriverLocationSingle,
    private val receiveOrderSocketListener: ReceiveOrderSocketListener,
    private val getOrdersQueueUseCase: GetOrdersQueueUseCase,
    private val removeOrderFromQueueListSocketListener: RemoveOrderFromQueueListSocketListener,
    private val driverAcceptedOrderSocketListener: DriverAcceptedOrderSocketListener,
    private val addOrderToOrderQueueSocketListener: AddOrderToOrderQueueSocketListener,
    private val driverChangedSocketListener: OrderDriverChangedSocketListener,
    private val orderCancellation: OrderCancellation
) {

    private val mutex = Mutex()
    private val scope = CoroutineScope(Dispatchers.Default)
    private var filter: Int = OrdersFilter.NEARBY
    private var location: ShgardiLatLng? = null
    private var allOrdersQueueResource: NetworkResource<HashMap<String, OrderModel>>? = null
    private val _orderPanelState = MutableStateFlow<OrderPanelUiState>(OrderPanelUiState.OrderQueueLoading)
    val orderPanelState = _orderPanelState.asStateFlow()

    init {
        initAddToOrderQueueFromSocketListener()
        initReceiveOrderFromSocketListener()
        initOnOrderAcceptedFromSocketListener()
        initRemoveOrderFromQueueSocketListener()
        initDriverChangedSocketListener()
        initOnOrderCancelled()

    }

    private fun initOnOrderCancelled() {
        orderCancellation.subscribe {
            removeOrderFromList(it?.orderId)
        }
    }

    private fun initDriverChangedSocketListener() {
        driverChangedSocketListener.subscribe {
            Timber.e("OnCancelledOrderUseCase driverChangedSocketListener $it")
            loadOrdersQueue()
        }
    }

    private fun initRemoveOrderFromQueueSocketListener() {
        removeOrderFromQueueListSocketListener.subscribe {
            removeOrderFromList(it)
            notifyOrdersQueue(location)
        }
    }

    private fun initOnOrderAcceptedFromSocketListener() {
        driverAcceptedOrderSocketListener.subscribe {
            removeOrderFromList(it)
            notifyOrdersQueue(location)
        }
    }

    private fun initAddToOrderQueueFromSocketListener() {
        addOrderToOrderQueueSocketListener.subscribe {
            it?.let { it1 -> newOrderFromSocket(it1) }
        }
    }

    private fun initReceiveOrderFromSocketListener() {
        receiveOrderSocketListener.subscribe {
            it?.let { it1 -> newOrderFromSocket(it1) }
        }
    }

    private fun removeOrderFromList(orderId: String?) {
        getAllOrderQueueMap().remove(orderId)
    }

    private fun newOrderFromSocket(it: OrderModel) {
        handlerOnReceiveOrder(it)
    }

    private fun newOrderFromNotification(it: OrderModel) {
        handlerOnReceiveOrder(it)
    }

    private fun handlerOnReceiveOrder(it: OrderModel) = synchronized(this) {
        val orderId = it.getOrderId()
        val order = getAllOrderQueueMap()[orderId]
        if (order == null) {
            //new order
            scope.launch { onNewOrderReceived(it) }
        }
    }

    private suspend fun onNewOrderReceived(
        it: OrderModel,
        coroutineContext: CoroutineContext = Dispatchers.Default
    ) = mutex.withLock {
        withContext(coroutineContext) {
            val driverState = getDriverStatusUseCase.invoke().data
            val canFetchOrdered = driverState?.canFetchOrdered() ?: false

            /*driver off or no active*/
            if (canFetchOrdered.not()) {
                setOrderPanelState(
                    OrderPanelUiState.OrderQueueSuccess(
                        listOf(
                            OrderPanelNotConnectedUiState()
                        )
                    )
                )
                return@withContext
            }

            /*Get current location*/
            setOrderPanelState(OrderPanelUiState.LocationLoading)
            val location = updateDriverLocationSingle.getCurrentLocation()
            if (location == null) {
                setOrderPanelState(OrderPanelUiState.LocationError)
                return@withContext
            }

            val orderId = it.getOrderId()
            getAllOrderQueueMap()[orderId] = it
            notifyOrdersQueue(location)
        }
    }

    private fun getAllOrderQueueMap() =
        allOrdersQueueResource?.data ?: hashMapOf<String, OrderModel>().let {
            allOrdersQueueResource = NetworkResource.success(it)
            it
        }

    private fun notifyOrdersQueue(location: ShgardiLatLng?) = synchronized(this) {
        location ?: return@synchronized
        val ordersListUiState = mutableListOf<OrderItemUiState<OrderPanelListener>>()
        val items = getOrderQueueList()
        val orderPanelListUiState = mapOrdersQueueToUiSate(location, items)

        /*If Empty order panel*/
        if (orderPanelListUiState.isEmpty()) {
            ordersListUiState.add(OrderPanelEmptyUiState())
            setOrderPanelState(OrderPanelUiState.OrderQueueSuccess(ordersListUiState))
            return
        }

        /*Map to order panel item ui state*/
        ordersListUiState.addAll(orderPanelListUiState)

        /*Orders Panel List*/
        setOrderPanelState(OrderPanelUiState.OrderQueueSuccess(ordersListUiState))

        /*Remove old orders that cancelled and reassigned*/
        orderCancellation.onNewOrders(items.map { it.getOrderId() })
    }

    private fun getOrderQueueList(): List<OrderModel> {
        return getAllOrderQueueMap().values.toList()
    }

    private suspend fun fetchOrdersQueue(
        location: ShgardiLatLng,
    ): NetworkResource<List<OrderModel>> {
        this.location = location
        allOrdersQueueResource = getOrdersQueueUseCase.invoke(location, filter)
            .map {
                val list = it.filterNotNull()
                val hashMap = HashMap<String, OrderModel>()
                list.forEach { model ->
                    hashMap[model.getOrderId()] = model
                }
                hashMap
            }
        return allOrdersQueueResource?.map { it.values.toList() } ?: NetworkResource.error(null)
    }

    private fun loadOrdersQueue() {
        CoroutineScope(Dispatchers.Default).launch {
            initOrderPanelUiState()
        }
    }

    fun refresh() {
        loadOrdersQueue()
    }

    suspend fun initOrderPanelUiState(coroutineContext: CoroutineContext = Dispatchers.Default) =
        withContext(coroutineContext) {
            Timber.e("initOrderPanelUiState")

            setOrderPanelState(OrderPanelUiState.OrderQueueLoading)
            val driverState = getDriverStatusUseCase.invoke().data
            val canFetchOrdered = driverState?.canFetchOrdered() ?: false

            /*driver off or no active*/
            if (canFetchOrdered.not()) {
                setOrderPanelState(
                    OrderPanelUiState.OrderQueueSuccess(
                        listOf(
                            OrderPanelNotConnectedUiState()
                        )
                    )
                )
                return@withContext
            }

            /*Get current location*/
            val location = updateDriverLocationSingle.getCurrentLocation()
            if (location == null) {
                setOrderPanelState(OrderPanelUiState.LocationError)
                return@withContext
            }
            this@OrdersQueue.location = location

            //fetch Order Panel
            fetchOrdersQueue(location)
            notifyOrdersQueue(location)
        }

    private fun mapOrdersQueueToUiSate(
        location: ShgardiLatLng,
        list: List<OrderModel>?
    ): List<OrderItemUiState<OrderPanelListener>> {
        val mutableList = mutableListOf<OrderItemUiState<OrderPanelListener>>()
        mutableList.addAll(list?.map { OrderPanelItemUiState(location, it) } ?: emptyList())
        return mutableList
    }

    private fun setOrderPanelState(state: OrderPanelUiState) {
        _orderPanelState.value = state
    }

    fun onFilterChange(filterType: Int) {
        this.filter = filterType
        refresh()
    }

    fun newOrderFromPushNotification(orderModel: OrderModel?) {
        orderModel?.let { handlerOnReceiveOrder(it) }
    }

    suspend fun getOrderQueue(coroutineContext: CoroutineContext = Dispatchers.Default) =
        withContext(coroutineContext) {
            val orderPanelStateCallback: (OrderPanelUiState?) -> List<OrderItemUiState<OrderPanelListener>>? =
                orderPanelStateCallback@{ orderPanelState ->
                    if (orderPanelState is OrderPanelUiState.LocationError)
                        return@orderPanelStateCallback emptyList()

                    if (orderPanelState is OrderPanelUiState.OrderQueueSuccess)
                        return@orderPanelStateCallback orderPanelState.ordersList.filterIsInstance<OrderPanelItemUiState>()

                    //else loading
                    return@orderPanelStateCallback null
                }

            val callbackResult = orderPanelStateCallback(_orderPanelState.value)
            if (callbackResult != null)
                return@withContext callbackResult

            return@withContext suspendCoroutine { continuation ->
                val orderPanelStateLivedata = _orderPanelState.asLiveData()
                CoroutineScope(Dispatchers.Main).launch{
                    orderPanelStateLivedata.observeForever(object : Observer<OrderPanelUiState> {
                        override fun onChanged(OrderPanelUiState : OrderPanelUiState?) {
                            Timber.e("initOrderQueue getOrderQueue onChanged $OrderPanelUiState")
                            val callbackResultObserved = orderPanelStateCallback(OrderPanelUiState)
                            if (callbackResultObserved != null) {
                                continuation.resume(callbackResultObserved)
                                orderPanelStateLivedata.removeObserver(this)
                            }
                        }
                    })
                }

            }
        }
}