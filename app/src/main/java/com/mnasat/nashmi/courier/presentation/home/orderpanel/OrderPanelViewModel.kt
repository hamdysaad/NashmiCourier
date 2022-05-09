package com.mnasat.nashmi.courier.presentation.home.orderpanel

import android.location.Location
import androidx.lifecycle.*
import base.shgardi.basestructure.data_layer.Resource
import com.google.android.gms.maps.model.LatLng
import com.mnasat.nashmi.courier.base.signalr.CourierSignalRService
import com.mnasat.nashmi.courier.data.remote.APICallResult
import com.mnasat.nashmi.courier.data.remote.toErrorMessage
import com.mnasat.nashmi.courier.data.repositories.repositries.MainFragmentRepo
import com.mnasat.nashmi.courier.data.repositories.repositries.OrderRepo
import com.mnasat.nashmi.courier.domain.models.requests.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.domain.models.requests.OrderQueueRequest
import com.mnasat.nashmi.courier.domain.models.responses.GetDriverStatusResponse
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.utiles.OrdersFilter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import timber.log.Timber

class OrderPanelViewModel(
    val orderRepo: OrderRepo,
    val repo: MainFragmentRepo,
    val courierSignalRService: CourierSignalRService
) : ViewModel() {

    val currentLocation = MutableLiveData<Location?>()
    val errorMessage = MutableLiveData<String>()
    var statusLiveDate = MutableLiveData<Resource<Boolean?>>()
    var currentLocaton: Location? = null
    val orderedCanceledSocket = courierSignalRService.orderedCanceled.asLiveData()
    val orderedUpdatedSocket = courierSignalRService.orderStatusUpdated.asLiveData()


    val removeOrderFromListQueueSocket =
        Transformations.map(courierSignalRService.removeOrderFromListQueue.asLiveData()) { orderId ->

            Timber.e("removeOrderFromListQueueSocket $orderId")
            orderId ?: return@map null

            orderQueueRes.value?.data?.forEach {
                if (it?.id == orderId) {
                    orderQueueRes.value?.data?.remove(it)
                    return@map orderQueueRes.value?.data
                }
            }

            null
        }


    val addOrderToQueueFromSocket = Transformations.map(courierSignalRService.addToOrderQueue.asLiveData()) {

        try {
            Timber.e("recievedOrder $it")
            it?.let { orderModel ->
                if (!isOrderExist(orderModel)) {
                    orderQueueRes.value?.data?.add(orderModel)
                    return@map orderQueueRes.value?.data
                }
            }
        } catch (ex: Exception) {
            ex.printStackTrace()
        }

        null
    }


    val orderQueueReqLD = MutableLiveData<OrderQueueRequest>()

    val orderQueueRes = Transformations.switchMap(orderQueueReqLD) {
        orderRepo.getOrderQueue(it)
    }

    private fun isOrderExist(orderModel: OrderModel): Boolean {
        orderQueueRes.value?.let { list ->
            list.data?.forEach {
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


        viewModelScope.launch(Dispatchers.Main) {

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


    fun getOrderQueue(latLng: LatLng?, filter: Int = OrdersFilter.NEARBY) {
        currentLocaton = Location("").apply {
            latitude = latLng?.latitude ?: 0.0
            longitude = latLng?.longitude ?: 0.0
        }


        orderQueueReqLD.value = OrderQueueRequest(latLng, filter)


    }

    fun refresh() {

        orderQueueReqLD.value?.let {
            orderQueueReqLD.value = it
        }

    }
}