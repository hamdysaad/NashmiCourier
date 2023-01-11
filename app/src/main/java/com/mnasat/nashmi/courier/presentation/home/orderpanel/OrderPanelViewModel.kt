package com.mnasat.nashmi.courier.presentation.home.orderpanel

import androidx.lifecycle.*
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.huawei.map_handler.ShgardiLatLng
import com.mnasat.nashmi.courier.data.repositories.repositries.MainFragmentRepo
import com.mnasat.nashmi.courier.data.repositories.repositries.OrderRepo
import com.mnasat.nashmi.courier.domain.models.requests.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.domain.models.requests.OrderQueueRequest
import com.mnasat.nashmi.courier.domain.usecases.courierprofile.GetDriverStatusUseCase
import com.mnasat.nashmi.courier.domain.usecases.courierprofile.SetDriverConnectionStatusUseCase
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.odrd.custom.OdrdManager
import com.mnasat.nashmi.courier.presentation.utiles.OrdersFilter
import com.mnasat.nashmi.courier.socket.CourierSocket
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class OrderPanelViewModel @Inject constructor(
    val orderRepo: OrderRepo,
    val repo: MainFragmentRepo,
    val courierSignalRService: CourierSocket,
    val odrdManager: OdrdManager,
    private val getDriverStatusUseCase: GetDriverStatusUseCase,
    private val setDriverConnectionStatus: SetDriverConnectionStatusUseCase
) : ViewModel() {

    val errorMessage = MutableLiveData<String>()
    val orderedCanceledSocket = courierSignalRService.orderedCanceled.asLiveData()
    val orderedUpdatedSocket = courierSignalRService.orderStatusUpdated.asLiveData()

    private val _driverStatus = MutableStateFlow(DriverStatusUiState())
    val driverStatus = _driverStatus.asStateFlow()

    val removeOrderFromListQueueSocket =
        Transformations.map(courierSignalRService.removeOrderFromListQueue.asLiveData()) { orderId ->
            Timber.e("removeOrderFromListQueueSocket $orderId")
            orderId ?: return@map null
            val orderList = getOrderListQueue()
            orderList?.forEach {
                if (it?.id == orderId) {
                    orderList.remove(it)
                    return@map orderQueueRes.value?.data
                }
            }

            null
        }

    private fun getOrderListQueue() = orderQueueRes.value?.data?.let { it.second }


    val addOrderToQueueFromSocket =
        Transformations.map(courierSignalRService.addToOrderQueue.asLiveData()) {
            try {
                Timber.e("recievedOrder $it")
                it?.let { orderModel ->
                    if (!isOrderExist(orderModel)) {
                        getOrderListQueue()?.add(orderModel)
                        return@map orderQueueRes.value?.data
                    }
                }
            } catch (ex: Exception) {
                ex.printStackTrace()
            }

            null
        }


    private val orderQueueReqLD = MutableLiveData<OrderQueueRequest>()
    val orderQueueRes = Transformations.switchMap(orderQueueReqLD) {
        orderRepo.getOrderQueue(it)
    }

    private fun isOrderExist(orderModel: OrderModel): Boolean {
        orderQueueRes.value?.let { list ->
            getOrderListQueue()?.forEach {
                if (it?.id == orderModel.id)
                    return true
            }
        }

        return false
    }

    @Synchronized
    fun changeDriverStatus(
        model: ChangeDriverStatusModel,
        onSuccess: (DriverStatusUiState) -> Unit = {}
    ) {
        viewModelScope.launch {
            _driverStatus.value = DriverStatusUiState.loadingState()
            val result = setDriverConnectionStatus.invoke(model)
            if (result.status == Status.SUCCESS && result.data != null) {
                _driverStatus.value = DriverStatusUiState.driverStatus(result.data!!)
                onSuccess.invoke(DriverStatusUiState.driverStatus(result.data!!))
                odrdManager.isOnline.postValue(result.data?.canFetchOrdered())
            }
        }
    }

    fun getDriverStatus(onSuccess: (DriverStatusUiState) -> Unit, onError: (String?) -> Unit) {
        viewModelScope.launch {
            _driverStatus.value = DriverStatusUiState.loadingState()
            val result = getDriverStatusUseCase.invoke()
            if (result.status == Status.SUCCESS && result.data != null) {
                _driverStatus.value = DriverStatusUiState.driverStatus(result.data!!)
                onSuccess.invoke(DriverStatusUiState.driverStatus(result.data!!))
                odrdManager.isOnline.postValue(result.data?.canFetchOrdered())
            } else {
                onError.invoke(result.message)
            }
        }
    }


    fun getOrderQueue(latLng: ShgardiLatLng?, filter: Int = OrdersFilter.NEARBY) {
        if (driverStatus.value.driverStatus?.canFetchOrdered() == true) {
            orderQueueReqLD.value = OrderQueueRequest(latLng, filter)
        }
    }

    fun getCurrentLocation() = orderQueueReqLD.value?.shgardiLatLng

    fun refresh() {
        orderQueueReqLD.value?.let {
            orderQueueReqLD.value = it
        }

    }
}