package com.mnasat.nashmi.courier.data.source.repositries


import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import base.shgardi.basestructure.data_layer.*
import com.mnasat.nashmi.courier.presentation.models.ShowUserConfirmedModel
import com.mnasat.nashmi.courier.domain.models.responses.AcceptOrderModel
import com.mnasat.nashmi.courier.domain.models.requests.CancelOrderModel
import com.mnasat.nashmi.courier.domain.models.requests.IssueInvoiceModel
import com.mnasat.nashmi.courier.data.remote.BaseRepository
import com.mnasat.nashmi.courier.data.remote.configrations.CourierBasicNetworkBoundResource
import com.mnasat.nashmi.courier.domain.models.requests.AcceptOrderSocketReq
import com.mnasat.nashmi.courier.domain.models.requests.OrderQueueRequest
import com.mnasat.nashmi.courier.domain.models.responses.OrderQueueResponse
import com.mnasat.nashmi.courier.presentation.utiles.*
import com.mnasat.nashmi.courier.base.signalr.SignalRService
import com.mnasat.nashmi.courier.base.signalr.SocketBoundResource
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.domain.models.responses.OrderDetailsRes
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.models.ShowPartnerConfirmedModel
import com.mnasat.nashmi.courier.presentation.models.UpdateOrderStatusModel
import retrofit2.Call
import timber.log.Timber

class OrderRepo(
    val apiService: ApiServices,
    val contextProviders: ContextProviders,
    val signalRService: SignalRService) : BaseRepository() {

    fun callGerOrderDetails(it: String): LiveData<Resource<OrderModel?>> {

        val liveData = MutableLiveData<Resource<OrderModel?>>()

        val map = HashMap<String, Any>()

        map["orderId"] = it

        object  : CourierBasicNetworkBoundResource<OrderModel?, OrderDetailsRes?>(contextProviders){
            override fun onResource(resource: Resource<OrderModel?>) {

                liveData.postValue(resource)
            }

            override fun saveCallResult(item: OrderDetailsRes?) {
                itemsData = item?.response?.order
            }

            override fun getResult(): OrderModel?  = itemsData

            override fun createCall(): Call<OrderDetailsRes?> {
                return apiService.getOrderDetailsCall(map)
            }

        }

        return  liveData

       /* return object : NetworkBoundResource<OrderModel?, OrderDetailsRes?>(contextProviders) {
            override fun createCall(): LiveData<ApiResponse<OrderDetailsRes?>> {
                return apiService.getOrderDetails(map)
            }

            override fun getResult(): OrderModel? = itemsData

            override fun saveCallResult(item: OrderDetailsRes?) {
                itemsData = item?.response?.order

                //cache orderDetails
            }
        }.asLiveData()*/
    }


    fun getOrderQueue(request: OrderQueueRequest): LiveData<Resource<MutableList<OrderModel?>?>> {

        val liveData = MutableLiveData<Resource<MutableList<OrderModel?>?>>()


        val map = LinkedHashMap<String, Any>()

        map["Location.Latitude"] = request.latLng?.latitude ?: 0.0
        map["Location.Longitude"] = request.latLng?.longitude ?: 0.0
        map["HighestPrice"] = (request.filter == OrdersFilter.HIGHEST_PRICE)

        object : CourierBasicNetworkBoundResource<MutableList<OrderModel?>?, OrderQueueResponse?>(contextProviders){
            override fun onResource(resource: Resource<MutableList<OrderModel?>?>) {

                var res = resource

                if(resource.status == Status.ERROR)
                    res = Resource.success(null)

                liveData.postValue(res)
            }

            override fun saveCallResult(item: OrderQueueResponse?) {
                itemsData = item?.response
            }

            override fun getResult(): MutableList<OrderModel?>?  = itemsData

            override fun createCall(): Call<OrderQueueResponse?> {
               return  apiService.getOrderQueueAsyncCall(map)
            }

        }

        /*return object : NetworkBoundResource<MutableList<OrderModel?>?, OrderQueueResponse?>(contextProviders) {
            override fun createCall(): LiveData<ApiResponse<OrderQueueResponse?>> {
                return MediatorLiveData<ApiResponse<OrderQueueResponse?>>().apply {

                    addSource(apiService.getOrderQueueAsync(map)){

                        var apiResponse : ApiResponse<OrderQueueResponse?> = it

                        if(it is ApiErrorResponse<*>)
                            apiResponse = ApiSuccessResponse<OrderQueueResponse?>(OrderQueueResponse().apply { response = ArrayList() } , null)

                        postValue(apiResponse)
                    }

                }
            }

            override fun getResult(): MutableList<OrderModel?>? = itemsData

            override fun saveCallResult(item: OrderQueueResponse?) {
                itemsData = item?.response
            }
        }.asLiveData()*/

        return  liveData

    }





    fun acceptOrderSocket(req: AcceptOrderSocketReq): LiveData<Resource<String?>> {

        return object : SocketBoundResource<String?>(contextProviders, signalRService) {

            override fun onInvokeSuccess(data: String?) {
                Timber.e("onInvokeSuccess ${getEvent()}")
            }

            override fun onInvokeError(it: String?) {
                Timber.e("it")
            }

            override fun getParameter(): Any = AcceptOrderModel().apply {
                orderId = req.orderModel.id
            }

            override fun getEvent(): String = ACCEPT_ORDER_FROM_LIST_QUEUE

            override fun getMethodConfirm(): LiveData<Resource<String?>> {

                return MediatorLiveData<Resource<String?>>().apply {
                    addSource(signalRService.driverAcceptedOrder) {
                        val resource = if (it.data == true) Resource.success(req.orderModel.id) else Resource.error<String?>(null)
                        postValue(resource)
                    }
                }

            }

        }.asLiveData()

    }

    fun invokeOrderUpdateStatus(updateOrderStatusModel: UpdateOrderStatusModel): LiveData<Resource<OrderModel?>> {

        return object : SocketBoundResource<OrderModel?>(contextProviders, signalRService) {

            override fun onInvokeSuccess(data: OrderModel?) {
                Timber.e("onInvokeSuccess ${getEvent()}")
            }

            override fun onInvokeError(it: String?) {
                Timber.e("it")
            }

            override fun getParameter(): Any = updateOrderStatusModel

            override fun getEvent(): String = UPDATE_ORDER_STATE


        }.asLiveData()

    }


    fun invokeSendIssueInvoice(it: IssueInvoiceModel): LiveData<Resource<Boolean?>> {


        return object : SocketBoundResource<Boolean?>(contextProviders, signalRService) {

            override fun onInvokeSuccess(data: Boolean?) {
                Timber.e("onInvokeSuccess ${getEvent()}")
            }

            override fun onInvokeError(it: String?) {
                Timber.e("it")
            }

            override fun getParameter(): Any = it

            override fun getEvent(): String = ISSUE_INVOICE

            override fun getSuccessData(): Boolean = true


        }.asLiveData()
    }

    fun cancelOrderBySocket(it: CancelOrderModel): LiveData<Resource<Boolean?>> {

        return object : SocketBoundResource<Boolean?>(contextProviders, signalRService) {

            override fun onInvokeSuccess(data: Boolean?) {
                Timber.e("onInvokeSuccess ${getEvent()}")
            }

            override fun onInvokeError(it: String?) {
                Timber.e("it")
            }

            override fun getParameter(): Any = it

            override fun getEvent(): String = DRIVER_CANCEL_ORDER

            override fun getSuccessData(): Boolean = true

        }.asLiveData()
    }



    fun showUserConfirmedMode(it: ShowUserConfirmedModel): LiveData<Resource<Boolean?>> {

        return object : SocketBoundResource<Boolean?>(contextProviders, signalRService) {

            override fun onInvokeSuccess(data: Boolean?) {
                Timber.e("onInvokeSuccess ${getEvent()}")
            }

            override fun onInvokeError(it: String?) {
                Timber.e("it")
            }

            override fun getParameter(): Any = it

            override fun getEvent(): String = ShowUserConfirmed

            override fun getSuccessData(): Boolean = true

        }.asLiveData()


    }

    fun showPartnerConfirmedMode(it: ShowPartnerConfirmedModel): LiveData<Resource<Boolean?>> {
        Timber.e("showPartnerConfirmedMode()")


        return object : SocketBoundResource<Boolean?>(contextProviders, signalRService) {

            override fun onInvokeSuccess(data: Boolean?) {
                Timber.e("onInvokeSuccess ${getEvent()}")
            }

            override fun onInvokeError(it: String?) {
                Timber.e("it")
            }

            override fun getParameter(): Any = it

            override fun getEvent(): String = ShowStorePickupConfirmed

            override fun getSuccessData(): Boolean = true

        }.asLiveData()


    }

}