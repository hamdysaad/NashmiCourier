package com.mnasat.nashmi.courier.domain.usecases.orders

import androidx.lifecycle.asLiveData
import base.shgardi.basestructure.app_base.auth.ShgardiAuthenticate
import com.mnasat.nashmi.courier.data.repositories.orders.OrdersRepository
import com.mnasat.nashmi.courier.domain.models.responses.RunningOrdersResponse
import com.mnasat.nashmi.courier.socket.CourierSocket
import com.shgardi.network.NetworkResource
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.CoroutineContext

@Singleton
class GetRunningOrdersUseCase @Inject constructor(
    private val authenticate: ShgardiAuthenticate,
    private val repo: OrdersRepository,
    private val socket: CourierSocket,
    private val onOrderCancelledUseCase: OnOrderCancelledUseCase
) {
    private val mutex = Mutex()

    private val _currentOrdersState = MutableStateFlow<NetworkResource<List<RunningOrdersResponse>>>(NetworkResource.loading())
    val currentOrdersState: StateFlow<NetworkResource<List<RunningOrdersResponse>>> = _currentOrdersState

    init {
        initRunningOrders()
        initOnOrderStatusUpdated()
        initOnOrderCancelled()
        initOnOrderRequested()
    }

    private fun initOnOrderRequested() {

    }

    private fun initOnOrderCancelled() {
        onOrderCancelledUseCase.setOnOrderCancelCallback {
            loadRunningOrders()
        }
    }

    private fun initOnOrderStatusUpdated() {
        socket.orderStatusUpdated.asLiveData().observeForever{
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
        CoroutineScope(Dispatchers.Default).launch {
            _currentOrdersState.value = NetworkResource.loading()
            getRunningOrders()
        }
    }

    fun refresh() = loadRunningOrders()

   suspend fun refreshAwait(): NetworkResource<List<RunningOrdersResponse>> {
       _currentOrdersState.value = NetworkResource.loading()
      return getRunningOrders()
   }

    suspend fun getRunningOrders(coroutineContext: CoroutineContext = Dispatchers.Default) = withContext(coroutineContext){
        mutex.withLock {
            var runningOrdersResource = _currentOrdersState.value
            if (runningOrdersResource.data.isNullOrEmpty().not())
                return@withLock runningOrdersResource
            _currentOrdersState.value = NetworkResource.loading()
            _currentOrdersState.value = repo.getRunningOrders().map { it?.response?.filterNotNull() ?: emptyList() }
            runningOrdersResource = _currentOrdersState.value
            return@withLock runningOrdersResource
        }
    }
}