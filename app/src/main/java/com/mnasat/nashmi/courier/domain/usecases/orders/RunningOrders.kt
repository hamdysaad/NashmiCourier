package com.mnasat.nashmi.courier.domain.usecases.orders

import com.mnasat.nashmi.courier.domain.models.responses.RunningOrdersResponse
import com.mnasat.nashmi.courier.domain.order_paid.OrderPaid
import com.mnasat.nashmi.courier.domain.order_paid.OrderPaidListener
import com.mnasat.nashmi.courier.domain.order_payment_type_update.OnOrderPaymentTypeUpdatedListener
import com.mnasat.nashmi.courier.domain.order_payment_type_update.OrderPaymentTypeUpdated
import com.mnasat.nashmi.courier.domain.usecases.orders.order_cancellation.OrderCancellation
import com.mnasat.nashmi.courier.domain.usecases.orders.socket.DriverAcceptedOrderSocketListener
import com.mnasat.nashmi.courier.domain.usecases.orders.socket.OrderDriverChangedSocketListener
import com.mnasat.nashmi.courier.domain.usecases.orders.socket.OrderDropOffUpdatedSocketListener
import com.mnasat.nashmi.courier.domain.usecases.orders.socket.OrderStatusUpdatedSocketListener
import com.mnasat.nashmi.courier.socket.CourierSocket
import com.shgardi.basecore.pref.ShgardiAuthenticate
import com.shgardi.network.NetworkResource
import com.shgardi.network.Status
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.CoroutineContext

@Singleton
class RunningOrders @Inject constructor(
    private val authenticate: ShgardiAuthenticate,
    private val socket: CourierSocket,
    private val orderCancellation: OrderCancellation,
    private val getRunningOrdersUseCase: GetRunningOrdersUseCase,
    private val driverAcceptedOrderSocketListener: DriverAcceptedOrderSocketListener,
    private val driverChangedSocketListener: OrderDriverChangedSocketListener,
    private val orderStatusUpdatedSocketListener: OrderStatusUpdatedSocketListener,
    private val orderPaid: OrderPaid,
    private val orderPaymentTypeUpdated: OrderPaymentTypeUpdated,
    private val orderUpdateMethod: OrderDropOffUpdatedSocketListener
) : OnOrderPaymentTypeUpdatedListener, OrderPaidListener {
    private val mutex = Mutex()

    private val _currentOrdersState =
        MutableStateFlow<NetworkResource<List<RunningOrdersResponse>>>(NetworkResource.loading())
    val currentOrdersState: StateFlow<NetworkResource<List<RunningOrdersResponse>>> =
        _currentOrdersState

    init {
        initRunningOrders()
        initOnOrderStatusUpdated()
        initOnOrderCancelled()
        initOnOrderAcceptedFromSocketListener()
        initDriverChangedSocketListener()
        initOnOrderPaid()
        initOrderPaymentTypeUpdated()
        listenOnOrderUpdatedSocketEvent()
    }

    private fun listenOnOrderUpdatedSocketEvent() {
        orderUpdateMethod.subscribe{
            refresh()
        }
    }

    private fun initOrderPaymentTypeUpdated() {
        orderPaymentTypeUpdated.onOrderPaymentTypeUpdatedListener(this)
    }

    private fun initOnOrderPaid() {
        orderPaid.onOrderPaidListener(this)
    }

    private fun initDriverChangedSocketListener() {
        driverChangedSocketListener.subscribe {
            Timber.e("OnCancelledOrderUseCase driverChangedSocketListener $it")
            loadRunningOrders()
        }
    }

    private fun initOnOrderAcceptedFromSocketListener() {
        driverAcceptedOrderSocketListener.subscribe {
            loadRunningOrders()
        }
    }


    private fun initOnOrderCancelled() {
        orderCancellation.subscribe {
            loadRunningOrders()
        }
    }

    private fun initOnOrderStatusUpdated() {
        orderStatusUpdatedSocketListener.subscribe {
            loadRunningOrders()
        }
    }

    private fun initRunningOrders() {
        authenticate.getOnAuthenticatedAbservable().observeForever {
            if (it.isLoggedIn)
                loadRunningOrders()
            else
                _currentOrdersState.value = NetworkResource.empty()
        }
    }

    private fun loadRunningOrders() {
        Timber.e("loadRunningOrders")
        CoroutineScope(Dispatchers.Default).launch {
            _currentOrdersState.value = NetworkResource.loading()
            getRunningOrders()
        }
    }

    fun refresh() = loadRunningOrders()

    suspend fun refreshAwait(): NetworkResource<List<RunningOrdersResponse>> {
        Timber.e("refreshAwait")
        _currentOrdersState.value = NetworkResource.loading()
        return getRunningOrders()
    }

    suspend fun getRunningOrders(coroutineContext: CoroutineContext = Dispatchers.Default) =
        withContext(coroutineContext) {
            Timber.e("getRunningOrders _currentOrdersState.value : ${_currentOrdersState.value}")
            mutex.withLock {
                Timber.e("getRunningOrders withLock _currentOrdersState.value : ${_currentOrdersState.value}")
                var runningOrdersResource = _currentOrdersState.value
                if (runningOrdersResource.status == Status.SUCCESS && runningOrdersResource.data != null)
                    return@withLock runningOrdersResource
                _currentOrdersState.value = NetworkResource.loading()
                _currentOrdersState.value = getRunningOrdersUseCase.invoke(coroutineContext)
                runningOrdersResource = _currentOrdersState.value
                return@withLock runningOrdersResource
            }
        }

    override fun onOrderPaymentTypeUpdated(orderId: String?) {
        refresh()
    }

    override fun onOrderPaid(orderId: String?) {
        refresh()
    }
}