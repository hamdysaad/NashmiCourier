package com.mnasat.nashmi.courier.revamp.order


import android.os.CountDownTimer
import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.MutableLiveData
import base.shgardi.basestructure.data_layer.*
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
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import timber.log.Timber

class OrderRepo(
        val apiService: ApiService,
        val contextProviders: ContextProviders,
        val signalRService: SignalRService,
        val orderPref: OrderPref) : BaseRepository(){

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
                return apiService.getOrderQueueAsync(map)
            }

            override fun getResult(): List<OrderModel?>? = itemsData

            override fun saveCallResult(item: OrderQueueResponse?) {
                itemsData = item?.response
            }
        }.asLiveData()

    }

    fun acceptOrderSocket(req: AcceptOrderSocketReq): MutableLiveData<Resource<String?>> {


        val liveData = MediatorLiveData<Resource<String?>>()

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

        return liveData

        /*val liveData = MediatorLiveData<Resource<String?>>()

        liveData.postValue(Resource.loading(null))


        val counter = object  : CountDownTimer(10 * 1000 , 1 * 1000){
            override fun onFinish() {
                liveData.postValue(Resource.error<String?>(null , null ))
            }

            override fun onTick(millisUntilFinished: Long) {}
        }

        val acceptModel = AcceptOrderModel().apply {
            orderId = req.orderModel.id
        }

        val vent = if (req.fromQueue) ACCEPT_ORDER_FROM_LIST_QUEUE else ACCEPT_ORDER

        liveData.postValue(Resource.loading(null))


        signalRService.invokeMethod(event = vent, parameters = acceptModel, onSuccess = {

            counter.cancel()
            counter.start()

            liveData.removeSource(signalRService.driverAcceptedOrder)

            liveData.addSource(signalRService.driverAcceptedOrder) {

                counter.cancel()

                liveData.removeSource(signalRService.driverAcceptedOrder)

                if (it.status == Status.SUCCESS) {
                    liveData.postValue(if(it.data == true) Resource.success(req.orderModel.id) else null)
//                    signalRService.orderDismissed.postValue(req.orderModel.id)
                } else
                    liveData.postValue(Resource.error("Error "))

            }


        }, onError = {
            liveData.postValue(Resource.error(it))
            counter.cancel()
        })


        return liveData*/

    }

    fun invokeOrderUpdateStatus(updateOrderStatusModel : UpdateOrderStatusModel): LiveData<Resource<OrderModel?>> {

        return object : SocketBoundResource<OrderModel?>(contextProviders , signalRService){

            override fun onInvokeSuccess(data: OrderModel?) {
                Timber.e("onInvokeSuccess ${getEvent()}")
            }

            override fun onInvokeError(it: String?) {
                Timber.e("it")
            }

            override fun getParameter(): Any = updateOrderStatusModel

            override fun getEvent(): String = UPDATE_ORDER_STATE

            override fun getMethodConfirm(): LiveData<Resource<OrderModel?>>? =  signalRService.orderStatusUpdated



        }.asLiveData()



        /*val liveData = MediatorLiveData<Resource<OrderModel?>>()

        liveData.postValue(Resource.loading(null))

        var counter : CountDownTimer ? = null


        GlobalScope.launch(contextProviders.IO) {


            GlobalScope.launch(contextProviders.Main) {

                counter = object  : CountDownTimer(10 * 1000 , 1 * 1000){
                    override fun onFinish() {
                        liveData.postValue(Resource.error<OrderModel?>(null , null ))
                    }

                    override fun onTick(millisUntilFinished: Long) {}
                }
            }


            liveData.postValue(Resource.loading(null))


            val orderStatusUpdated = signalRService.orderStatusUpdated

            signalRService.invokeMethod(event = UPDATE_ORDER_STATE, parameters = updateOrderStatusModel, onSuccess = {

                counter?.cancel()
                counter?.start()

                GlobalScope.launch(contextProviders.Main) {
                    liveData.removeSource(orderStatusUpdated)
                    liveData.addSource(orderStatusUpdated) {
                        counter?.cancel()
                        liveData.removeSource(orderStatusUpdated)
                        if (it.status == Status.SUCCESS) {
                            liveData.postValue( Resource.success(it.data) )
                        } else
                            liveData.postValue(Resource.error<OrderModel?>(null , null ))
                    }
                }

            }, onError = {
                liveData.postValue(Resource.error(it))
                counter?.cancel()
            })

        }

        return liveData*/

    }


    fun invokeSendIssueInvoice(it: IssueInvoiceModel): LiveData<Resource<Boolean?>>  {


        return object : SocketBoundResource<Boolean?>(contextProviders , signalRService){

            override fun onInvokeSuccess(data : Boolean?) {
                Timber.e("onInvokeSuccess ${getEvent()}")
            }

            override fun onInvokeError(it: String?) {
                Timber.e("it")
            }

            override fun getParameter(): Any = it

            override fun getEvent(): String = ISSUE_INVOICE

            override fun getSuccessData(): Boolean? = true

        }.asLiveData()



        /*val liveData = MediatorLiveData<Resource<Boolean?>>()

        liveData.postValue(Resource.loading(null))

        var counter : CountDownTimer ? = null


        GlobalScope.launch(contextProviders.IO) {


            GlobalScope.launch(contextProviders.Main) {

                counter = object  : CountDownTimer(10 * 1000 , 1 * 1000){
                    override fun onFinish() {
                        liveData.postValue(Resource.error<Boolean?>(null , null ))
                    }

                    override fun onTick(millisUntilFinished: Long) {}
                }
            }

            liveData.postValue(Resource.loading(null))


            signalRService.invokeMethod(event = ISSUE_INVOICE, parameters = it, onSuccess = {
                counter?.cancel()
                liveData.postValue( Resource.success(true) )

            }, onError = {
                liveData.postValue(Resource.error(it))
                counter?.cancel()
            })

        }

        return liveData
*/



        /*val liveData = MediatorLiveData<Resource<Boolean?>>()

        liveData.postValue(Resource.loading(null))



        val counter = object  : CountDownTimer(10 * 1000 , 1 * 1000){
            override fun onFinish() {
                liveData.postValue(Resource.error<Boolean?>(null , null ))
            }

            override fun onTick(millisUntilFinished: Long) {}
        }


        liveData.postValue(Resource.loading(null))


        val orderStatusUpdated = signalRService.invoiceIssued

        signalRService.invokeMethod(event = ISSUE_INVOICE, parameters = it, onSuccess = {

            counter.cancel()

            liveData.postValue( Resource.success(true) )

            *//*liveData.removeSource(orderStatusUpdated)

            liveData.addSource(orderStatusUpdated) {

                counter.cancel()

                liveData.removeSource(orderStatusUpdated)

                if (it.status == Status.SUCCESS) {
                    liveData.postValue( Resource.success(it.data) )
                } else
                    liveData.postValue(Resource.error<JsonObject?>(null , null ))
            }*//*

        }, onError = {
            liveData.postValue(Resource.error(it))
            counter.cancel()
        })


        return liveData*/
    }

    fun cancelOrderBySocket(it: CancelOrderModel): LiveData<Resource<Boolean?>> {

        // // signalRService.sendMessage(DRIVER_CANCEL_ORDER, request)
        return object : SocketBoundResource<Boolean?>(contextProviders , signalRService){

            override fun onInvokeSuccess(data : Boolean?) {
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

}