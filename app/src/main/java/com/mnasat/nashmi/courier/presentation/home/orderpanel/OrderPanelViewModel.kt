package com.mnasat.nashmi.courier.presentation.home.orderpanel

import androidx.lifecycle.*
import base.shgardi.basestructure.gms_hms.ShgardiLatLng
import com.shgardi.network.Status
import com.mnasat.nashmi.courier.data.repositories.repositries.HitMapRepository
import com.mnasat.nashmi.courier.data.repositories.repositries.OrderRepo
import com.mnasat.nashmi.courier.domain.models.requests.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.domain.usecases.courierprofile.GetDriverStatusUseCase
import com.mnasat.nashmi.courier.domain.usecases.courierprofile.SetDriverConnectionStatusUseCase
import com.mnasat.nashmi.courier.domain.usecases.orders.GetOrdersQueueUseCase
import com.mnasat.nashmi.courier.domain.usecases.orders.GetRunningOrdersUseCase
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.orders.OrderItemUiState
import com.mnasat.nashmi.courier.presentation.orders.orderpanel.OrderPanelEmptyUiState
import com.mnasat.nashmi.courier.presentation.orders.orderpanel.OrderPanelItemUiState
import com.mnasat.nashmi.courier.presentation.orders.orderpanel.OrderPanelNotConnectedUiState
import com.mnasat.nashmi.courier.presentation.utiles.OrdersFilter
import com.mnasat.nashmi.courier.socket.CourierSocket
import com.shgardi.network.NetworkResource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class OrderPanelViewModel @Inject constructor(
    val orderRepo: OrderRepo,
    val repo: HitMapRepository,
    val courierSignalRService: CourierSocket,
    private val getRunningOrdersUseCase: GetRunningOrdersUseCase,
    private val getDriverStatusUseCase: GetDriverStatusUseCase,
    private val getOrdersQueueUseCase: GetOrdersQueueUseCase,
    private val setDriverConnectionStatus: SetDriverConnectionStatusUseCase
) : ViewModel() {

    private val filter: Int = OrdersFilter.NEARBY

    val errorMessage = MutableLiveData<String>()
    val orderedCanceledSocket = courierSignalRService.orderedCanceled.asLiveData()
    val orderedUpdatedSocket = courierSignalRService.orderStatusUpdated.asLiveData()

    private val _driverStatus = MutableStateFlow(DriverStatusUiState())
    val driverStatus = _driverStatus.asStateFlow()

    private val _orderPanelState = MutableStateFlow<OrderPanelUiState>(OrderPanelUiState.GetDriverStatusLoading)
    val orderPanelState = _orderPanelState.asStateFlow()


//    val removeOrderFromListQueueSocket = Transformations.map(courierSignalRService.removeOrderFromListQueue.asLiveData()) { orderId ->
//            Timber.e("removeOrderFromListQueueSocket $orderId")
//            orderId ?: return@map null
//            val orderList = getOrderListQueue()
//            orderList?.forEach {
//                if (it?.id == orderId) {
//                    orderList.remove(it)
//                    return@map orderQueueRes.value?.data
//                }
//            }
//
//            null
//        }


    fun initOrderPanel(networkResource: NetworkResource<ShgardiLatLng>) {
        Timber.e("initOrderPanel $networkResource")
        when (networkResource.status) {
            Status.LOADING -> _orderPanelState.value = OrderPanelUiState.LocationLoading
            Status.SUCCESS -> {
                val location = networkResource.data
                initOrderPanelUiState(location)
            }
            else -> _orderPanelState.value = OrderPanelUiState.LocationError
        }
    }

    private fun initOrderPanelUiState(location: ShgardiLatLng?) {
        Timber.e("initOrderPanelUiState $location")
        viewModelScope.launch {
            if (location == null) {
                setOrderPanelState(OrderPanelUiState.LocationError)
                return@launch
            }

            val driverState = getDriverStatusUseCase.invoke().data
            val canFetchOrdered = driverState?.canFetchOrdered() ?: false
            val ordersListUiState = mutableListOf<OrderItemUiState<OrderPanelListener>>()

            /*driver off or no active*/
            if (canFetchOrdered.not()) {
                ordersListUiState.add(OrderPanelNotConnectedUiState())
                setOrderPanelState(OrderPanelUiState.OrderQueueSuccess(ordersListUiState, driverState))
                return@launch
            }

            val runningOrders = getRunningOrdersUseCase.getRunningOrders()
            driverState?.enabled = runningOrders.data?.isEmpty() ?: true

            //fetch Order Panel
            val orderPanelListUiState = getOrderPanelListUiState(location)

            /*If Empty order panel*/
            if (orderPanelListUiState.isEmpty()) {
                ordersListUiState.add(OrderPanelEmptyUiState())
                setOrderPanelState(OrderPanelUiState.OrderQueueSuccess(ordersListUiState, driverState))
                return@launch
            }

            /*Map to order panel item ui state*/
            ordersListUiState.addAll(orderPanelListUiState)

            /*Orders Panel List*/
            setOrderPanelState(OrderPanelUiState.OrderQueueSuccess(ordersListUiState, driverState))

        }
    }

    private fun setOrderPanelState(state: OrderPanelUiState) {
        _orderPanelState.value = state
    }

    private suspend fun getOrderPanelListUiState(location: ShgardiLatLng): List<OrderPanelItemUiState> {
        return getOrdersQueueUseCase.getOrdersQueue(
            location,
            filter
        ).data?.map { OrderPanelItemUiState(location, it) } ?: emptyList()
    }


//    private fun getOrderListQueue() = orderQueueRes.value?.data?.let { it.second }


//    val addOrderToQueueFromSocket =
//        Transformations.map(courierSignalRService.addToOrderQueue.asLiveData()) {
//            try {
//                Timber.e("recievedOrder $it")
//                it?.let { orderModel ->
//                    if (!isOrderExist(orderModel)) {
//                        getOrderListQueue()?.add(orderModel)
//                        return@map orderQueueRes.value?.data
//                    }
//                }
//            } catch (ex: Exception) {
//                ex.printStackTrace()
//            }
//
//            null
//        }


    private fun isOrderExist(orderModel: OrderModel): Boolean {
//        orderQueueRes.value?.let { list ->
//            getOrderListQueue()?.forEach {
//                if (it?.id == orderModel.id)
//                    return true
//            }
//        }

        return false
    }

    @Synchronized
    fun changeDriverStatus(model: ChangeDriverStatusModel) {
        viewModelScope.launch {
            setOrderPanelState(OrderPanelUiState.setDriverStatusLoading)
            val result = setDriverConnectionStatus.invoke(model)
            _driverStatus.value = DriverStatusUiState.driverStatus(result.data!!)


//            if (result.status == Status.SUCCESS && result.data != null) {
//                _driverStatus.value = DriverStatusUiState.driverStatus(result.data!!) }
        }
    }

    fun getDriverStatus(onSuccess: (DriverStatusUiState) -> Unit, onError: (String?) -> Unit) {
        viewModelScope.launch {
            _driverStatus.value = DriverStatusUiState.loadingState()
            val result = getDriverStatusUseCase.invoke()
            if (result.status == Status.SUCCESS && result.data != null) {
                _driverStatus.value = DriverStatusUiState.driverStatus(result.data!!)
                onSuccess.invoke(DriverStatusUiState.driverStatus(result.data!!))
            } else {
                onError.invoke(result.message)
            }
        }
    }

    fun refresh(networkResource: NetworkResource<ShgardiLatLng>) {
       initOrderPanel(networkResource)
    }

    fun onOfflineStatusChanged(isOnline: Boolean?) {
        changeDriverStatus(ChangeDriverStatusModel(isOnline))
    }
}