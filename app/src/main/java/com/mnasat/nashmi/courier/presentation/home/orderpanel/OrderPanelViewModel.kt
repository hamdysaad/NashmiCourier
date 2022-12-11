package com.mnasat.nashmi.courier.presentation.home.orderpanel

import androidx.lifecycle.*
import base.shgardi.basestructure.gms_hms.ShgardiLatLng
import com.shgardi.network.Status
import com.mnasat.nashmi.courier.data.repositories.repositries.HitMapRepository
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
import com.mnasat.nashmi.courier.presentation.utiles.UpdateDriverLocationSingle
import com.mnasat.nashmi.courier.socket.CourierSocket
import com.shgardi.network.NetworkResource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class OrderPanelViewModel @Inject constructor(
    val repo: HitMapRepository,
    val courierSignalRService: CourierSocket,
    private val getRunningOrdersUseCase: GetRunningOrdersUseCase,
    private val getDriverStatusUseCase: GetDriverStatusUseCase,
    private val getOrdersQueueUseCase: GetOrdersQueueUseCase,
    private val setDriverConnectionStatus: SetDriverConnectionStatusUseCase,
    private val updateDriverLocationSingle: UpdateDriverLocationSingle
) : ViewModel() {

    private var filter: Int = OrdersFilter.NEARBY

    val errorMessage = MutableLiveData<String>()
    val orderedCanceledSocket = courierSignalRService.orderedCanceled.asLiveData()
    val orderedUpdatedSocket = courierSignalRService.orderStatusUpdated.asLiveData()

    val driverStatusStatus = getDriverStatusUseCase.driverStatusState

    private val _orderPanelState =
        MutableStateFlow<OrderPanelUiState>(OrderPanelUiState.OrderQueueLoading)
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


    init {
        initOrderPanelUiState()
    }

    private fun initOrderPanelUiState() {
        Timber.e("initOrderPanelUiState")
        viewModelScope.launch {

            val driverState = getDriverStatusUseCase.invoke().data
            val canFetchOrdered = driverState?.canFetchOrdered() ?: false
            val ordersListUiState = mutableListOf<OrderItemUiState<OrderPanelListener>>()

            /*driver off or no active*/
            if (canFetchOrdered.not()) {
                ordersListUiState.add(OrderPanelNotConnectedUiState())
                setOrderPanelState(OrderPanelUiState.OrderQueueSuccess(ordersListUiState))
                return@launch
            }

            /*Set location location*/
            setOrderPanelState(OrderPanelUiState.LocationLoading)
            /*Get current location*/
            val location = updateDriverLocationSingle.getCurrentLocation()

            if (location == null) {
                setOrderPanelState(OrderPanelUiState.LocationError)
                return@launch
            }


            //fetch Order Panel
            val orderPanelListUiState = getOrderPanelListUiState(location)

            /*If Empty order panel*/
            if (orderPanelListUiState.isEmpty()) {
                ordersListUiState.add(OrderPanelEmptyUiState())
                setOrderPanelState(OrderPanelUiState.OrderQueueSuccess(ordersListUiState))
                return@launch
            }

            /*Map to order panel item ui state*/
            ordersListUiState.addAll(orderPanelListUiState)

            /*Orders Panel List*/
            setOrderPanelState(OrderPanelUiState.OrderQueueSuccess(ordersListUiState))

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
    fun changeDriverStatus(isOn : Boolean): MutableStateFlow<NetworkResource<Boolean>> {
        return MutableStateFlow<NetworkResource<Boolean>>(NetworkResource.loading()).apply {
            viewModelScope.launch {
                val result = setDriverConnectionStatus.invoke(ChangeDriverStatusModel(isOn))
                value = result.map { isOn }
                getDriverStatusUseCase.loadDriverStatus()
                initOrderPanelUiState()
            }
        }
    }


    fun refresh() {
        initOrderPanelUiState()
    }


    fun onFilterChange(filterType: Int) {
        this.filter = filterType
        initOrderPanelUiState()
    }
}