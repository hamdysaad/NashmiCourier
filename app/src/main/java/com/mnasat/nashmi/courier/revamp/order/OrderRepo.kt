package com.mnasat.nashmi.courier.revamp.order


import android.provider.MediaStore
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import base.shgardi.basestructure.data_layer.*
import com.mnasat.nashmi.courier.model.ShowUserConfirmedModel
import com.mnasat.nashmi.courier.model.accept_order.AcceptOrderModel
import com.mnasat.nashmi.courier.model.cancel_order.CancelOrderModel
import com.mnasat.nashmi.courier.model.issue_invoice.IssueInvoiceModel
import com.mnasat.nashmi.courier.repo.repo.BaseRepository
import com.mnasat.nashmi.courier.revamp.base_integration.data.ApiService
import com.mnasat.nashmi.courier.revamp.home.order_details.AcceptOrderSocketReq
import com.mnasat.nashmi.courier.revamp.home.order_panel.OrderQueueRequest
import com.mnasat.nashmi.courier.revamp.home.order_panel.OrderQueueResponse
import com.mnasat.nashmi.courier.service.signalr.SignalRService
import com.mnasat.nashmi.courier.service.signalr.SocketBoundResource
import com.mnasat.nashmi.courier.socket.*
import com.mnasat.nashmi.courier.ui.multiple.bean.OrdersFilter
import com.mnasat.nashmi.courier.utilis.ISSUE_INVOICE
import timber.log.Timber

class OrderRepo(
        val apiService: ApiService,
        val contextProviders: ContextProviders,
        val signalRService: SignalRService) : BaseRepository() {

    fun callGerOrderDetails(it: String): LiveData<Resource<OrderModel?>> {

        val map = HashMap<String, Any>()

        map["orderId"] = it

        return object : NetworkBoundResource<OrderModel?, OrderDetailsRes?>(contextProviders) {
            override fun createCall(): LiveData<ApiResponse<OrderDetailsRes?>> {
                return apiService.getOrderDetails(map)
            }

            override fun getResult(): OrderModel? = itemsData

            override fun saveCallResult(item: OrderDetailsRes?) {
                itemsData = item?.response?.order

                //cache orderDetails
            }
        }.asLiveData()
    }


    fun getOrderQueue(request: OrderQueueRequest): LiveData<Resource<List<OrderModel?>?>> {


        val map = LinkedHashMap<String, Any>()

        map["Location.Latitude"] = request.latLng.latitude
        map["Location.Longitude"] = request.latLng.longitude
        map["HighestPrice"] = (request.filter == OrdersFilter.HIGHEST_PRICE)

        return object : NetworkBoundResource<List<OrderModel?>?, OrderQueueResponse?>(contextProviders) {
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

            override fun getResult(): List<OrderModel?>? = itemsData

            override fun saveCallResult(item: OrderQueueResponse?) {
                itemsData = item?.response
            }
        }.asLiveData()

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

            override fun getMethodConfirm(): LiveData<Resource<String?>>? {

                return MediatorLiveData<Resource<String?>>().apply {
                    addSource(signalRService.driverAcceptedOrder) {
                        val resource = if (it.data == true) Resource.success(req.orderModel.id) else Resource.error<String?>(null)
                        postValue(resource)
                    }
                }

            }

        }.asLiveData()


        /*val liveData = MediatorLiveData<Resource<String?>>()

        liveData.postValue(Resource.loading(null))

        var counter : CountDownTimer ? = null


        GlobalScope.launch(contextProviders.IO) {


            GlobalScope.launch(contextProviders.Main) {

                counter = object  : CountDownTimer(10 * 1000 , 1 * 1000){
                    override fun onFinish() {
                        liveData.postValue(Resource.error<String?>(null , null ))
                    }

                    override fun onTick(millisUntilFinished: Long) {}
                }
            }


            val acceptModel = AcceptOrderModel().apply {
                orderId = req.orderModel.id
            }

            val vent = if (req.fromQueue) ACCEPT_ORDER_FROM_LIST_QUEUE else ACCEPT_ORDER

            liveData.postValue(Resource.loading(null))


            val methodConfirm = signalRService.driverAcceptedOrder

            signalRService.invokeMethod(event = vent, parameters = acceptModel, onSuccess = {

                counter?.cancel()
                counter?.start()

                GlobalScope.launch(contextProviders.Main) {
                    liveData.removeSource(methodConfirm)
                    liveData.addSource(methodConfirm) {
                        counter?.cancel()
                        liveData.removeSource(methodConfirm)
                        if (it.status == Status.SUCCESS) {
                            liveData.postValue(if(it.data == true) Resource.success(req.orderModel.id) else null)
                        } else
                            liveData.postValue(Resource.error<String?>(null , null ))
                    }
                }

            }, onError = {
                liveData.postValue(Resource.error(it))
                counter?.cancel()
            })

        }

        return liveData*/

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

            override fun getMethodConfirm(): LiveData<Resource<OrderModel?>>? = signalRService.orderStatusUpdated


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

            override fun getSuccessData(): Boolean? = true

        }.asLiveData()
    }

    fun cancelOrderBySocket(it: CancelOrderModel , onInvokeSuccess : () -> Unit): LiveData<Resource<Boolean?>> {

        return object : SocketBoundResource<Boolean?>(contextProviders, signalRService) {

            override fun onInvokeSuccess(data: Boolean?) {
                Timber.e("onInvokeSuccess ${getEvent()}")
            }

            override fun onInvokeError(it: String?) {
                Timber.e("it")
            }

            override fun getParameter(): Any = it

            override fun getEvent(): String = DRIVER_CANCEL_ORDER

            override fun getSuccessData(): Boolean? = true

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

            override fun getSuccessData(): Boolean? = true

        }.asLiveData()



    }

}