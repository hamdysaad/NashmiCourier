package com.mnasat.nashmi.courier.presentation.home.orderpanel

import androidx.lifecycle.*
import base.shgardi.basestructure.data_layer.APICallResult
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.huawei.map_handler.ShgardiLatLng
import base.shgardi.basestructure.data_layer.toErrorMessage
import com.mnasat.nashmi.courier.data.repositories.repositries.MainFragmentRepo
import com.mnasat.nashmi.courier.data.repositories.repositries.OrderRepo
import com.mnasat.nashmi.courier.domain.models.requests.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.domain.models.requests.OrderQueueRequest
import com.mnasat.nashmi.courier.domain.models.responses.GetDriverStatusResponse
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.utiles.OrdersFilter
import com.mnasat.nashmi.courier.socket.CourierSocket
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import timber.log.Timber

class OrderPanelViewModel(
    val orderRepo: OrderRepo,
    val repo: MainFragmentRepo,
    val courierSignalRService: CourierSocket
) : ViewModel() {

    val errorMessage = MutableLiveData<String>()
    var statusLiveDate = MutableLiveData<Resource<Boolean?>>()
    val orderedCanceledSocket = courierSignalRService.orderedCanceled.asLiveData()
    val orderedUpdatedSocket = courierSignalRService.orderStatusUpdated.asLiveData()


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

    private fun getOrderListQueue() =orderQueueRes.value?.data?.let {it.second }


    val addOrderToQueueFromSocket = Transformations.map(courierSignalRService.addToOrderQueue.asLiveData()) {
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

    fun changeDriverStatus(request: ChangeDriverStatusModel) {
        viewModelScope.launch(Dispatchers.Main) {

            statusLiveDate.postValue(Resource.loading(false))

            when (val response = repo.changeDriverStatus(request)) {
                is APICallResult.Success<*> -> {
                    val driverStatusResponse = response.data as GetDriverStatusResponse
                    if (driverStatusResponse.response == null)
                        return@launch
                    statusLiveDate.postValue(Resource.success(driverStatusResponse.response?.isOnline))
                }

                is APICallResult.Error<*> -> {
                    statusLiveDate.postValue(
                        Resource.Companion.error(
                            response.toErrorMessage().toString()
                        )
                    )
                }
            }
        }
    }

    fun getDriverStatusLD(): MutableLiveData<Resource<Boolean?>> {
        val statusLiveDate = MutableLiveData<Resource<Boolean?>>()
        viewModelScope.launch {
            statusLiveDate.postValue(Resource.loading(null))
            when (val response = repo.getDriverStatus()) {
                is APICallResult.Success<*> -> {
                    val driverStatusResponse = response.data as GetDriverStatusResponse
                    statusLiveDate.postValue(
                        Resource.success(
                            driverStatusResponse.response?.isOnline ?: false
                        )
                    )
                }

                is APICallResult.Error<*> -> {
                    statusLiveDate.postValue(Resource.error(response.toErrorMessage().toString()))
                }
            }
        }

        return statusLiveDate
    }


    fun getOrderQueue(latLng: ShgardiLatLng?, filter: Int = OrdersFilter.NEARBY) {
        orderQueueReqLD.value = OrderQueueRequest(latLng, filter)
    }

    fun getCurrentLocation() = orderQueueReqLD.value?.shgardiLatLng

    fun refresh() {

        orderQueueReqLD.value?.let {
            orderQueueReqLD.value = it
        }

    }
}