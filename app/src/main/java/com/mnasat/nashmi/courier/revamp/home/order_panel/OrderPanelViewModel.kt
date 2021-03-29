package com.mnasat.nashmi.courier.revamp.home.order_panel

import android.location.Location
import androidx.lifecycle.*
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import com.google.android.gms.maps.model.LatLng
import com.mnasat.nashmi.courier.model.drivier_status.ChangeDriverStatusModel
import com.mnasat.nashmi.courier.model.drivier_status.DriverStatusResponse
import com.mnasat.nashmi.courier.repo.repo.APICallResult
import com.mnasat.nashmi.courier.repo.repo.toErrorMessage
import com.mnasat.nashmi.courier.revamp.home.main.MainFragmentRepo
import com.mnasat.nashmi.courier.revamp.order.OrderModel
import com.mnasat.nashmi.courier.revamp.order.OrderRepo
import com.mnasat.nashmi.courier.service.signalr.SignalRService
import com.mnasat.nashmi.courier.ui.multiple.bean.OrdersFilter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import timber.log.Timber


/*
* 2020-07-16 23:50:57.604 15361-15702/com.mnasat.nashmi.courier E/testSocket: ORDERED_DISMISSED listener=9ffc7f25-78d6-47c3-8651-12aead382fda
2020-07-16 23:50:57.614 15361-15702/com.mnasat.nashmi.courier E/testSocket: REMOVE_ORDER_FROM_LIST_QUEUE listener={"orderId":"9ffc7f25-78d6-47c3-8651-12aead382fda","cancelReason":null,"inQueue":false}*/

class OrderPanelViewModel(val orderRepo: OrderRepo, val repo : MainFragmentRepo, val signalRService: SignalRService) : ViewModel() {


    val currentLocation =  MutableLiveData<Location?>()

    val errorMessage = MutableLiveData<String>()

    var statusLiveDate = MutableLiveData<Resource<Boolean?>>()

    var currentLocaton: Location? = null

    val orderedCanceledSocket = signalRService.orderedCanceled

    val removeOrderFromListQueueSocket = Transformations.map(signalRService.removeOrderFromListQueue){orderId ->

        Timber.e("removeOrderFromListQueueSocket ${orderId}")
        orderId ?: return@map  null

        orderQueueRes.value?.data?.forEach{
            if(it?.id == orderId)  {
                orderQueueRes.value?.data?.remove(it)
                return@map  orderQueueRes.value?.data
            }
        }

       null
    }


    val addOrderToQueueFromSocket = Transformations.map(signalRService.addToOrderQueue) {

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

        orderQueueRes.value?.data?.let { list ->

            list.forEach {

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
                    val driverStatusResponse = response.data as DriverStatusResponse
                    if (driverStatusResponse.response == null)
                        return@launch
                    statusLiveDate.postValue(Resource.success(driverStatusResponse.response?.isOnline))
                }

                is APICallResult.Error<*> -> {
                    statusLiveDate.postValue(Resource.Companion.error(response.toErrorMessage().toString()))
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
                    val driverStatusResponse = response.data as DriverStatusResponse
                    if (driverStatusResponse.response == null)
                        return@launch
                    statusLiveDate.postValue(Resource.success(driverStatusResponse?.response?.isOnline ?: false))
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