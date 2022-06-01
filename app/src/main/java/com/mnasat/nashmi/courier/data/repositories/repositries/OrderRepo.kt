package com.mnasat.nashmi.courier.data.repositories.repositries


import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import base.shgardi.basestructure.data_layer.ContextProviders
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.socket.SocketService
import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.data.remote.BaseRepository
import com.mnasat.nashmi.courier.data.remote.configrations.CourierBasicNetworkBoundResource
import com.mnasat.nashmi.courier.domain.models.requests.AcceptOrderSocketReq
import com.mnasat.nashmi.courier.domain.models.requests.IssueInvoiceModel
import com.mnasat.nashmi.courier.domain.models.requests.OrderQueueRequest
import com.mnasat.nashmi.courier.domain.models.responses.AcceptOrderModel
import com.mnasat.nashmi.courier.domain.models.responses.OrderQueueResponse
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.models.UpdateOrderStatusModel
import com.mnasat.nashmi.courier.presentation.utiles.ACCEPT_ORDER_FROM_LIST_QUEUE
import com.mnasat.nashmi.courier.presentation.utiles.ISSUE_INVOICE
import com.mnasat.nashmi.courier.presentation.utiles.OrdersFilter
import com.mnasat.nashmi.courier.presentation.utiles.UPDATE_ORDER_STATE
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import retrofit2.Call

class OrderRepo(
    val apiService: ApiServices,
    val contextProviders: ContextProviders,
    val socketService: SocketService
) : BaseRepository() {


    fun getOrderQueue(request: OrderQueueRequest): LiveData<Resource<MutableList<OrderModel?>?>> {

        val liveData = MutableLiveData<Resource<MutableList<OrderModel?>?>>()

        val map = LinkedHashMap<String, Any>()

        map["Location.Latitude"] = request.shgardiLatLng?.latitude ?: 0.0
        map["Location.Longitude"] = request.shgardiLatLng?.longitude ?: 0.0
        map["HighestPrice"] = (request.filter == OrdersFilter.HIGHEST_PRICE)

        object : CourierBasicNetworkBoundResource<MutableList<OrderModel?>?, OrderQueueResponse?>(
            contextProviders
        ) {
            override fun onResource(resource: Resource<MutableList<OrderModel?>?>) {

                var res = resource

                if (resource.status == Status.ERROR)
                    res = Resource.success(null)

                liveData.postValue(res)
            }

            override fun saveCallResult(item: OrderQueueResponse?) {
                itemsData = item?.response
            }

            override fun getResult(): MutableList<OrderModel?>? = itemsData

            override fun createCall(): Call<OrderQueueResponse?> {
                return apiService.getOrderQueueAsyncCall(map)
            }
        }
        return liveData

    }

    fun acceptOrderSocket(req: AcceptOrderSocketReq, onErrorCallBack: ((String?) -> Unit)) {
        CoroutineScope(Dispatchers.IO).launch {
            socketService.invoke(
                ACCEPT_ORDER_FROM_LIST_QUEUE,
                AcceptOrderModel().apply {
                    orderId = req.orderModel.id
                }).let {
                if (it.status == Status.ERROR)
                    onErrorCallBack.invoke(it.message)
            }
        }
    }

    fun invokeOrderUpdateStatus(updateOrderStatusModel: UpdateOrderStatusModel): LiveData<Resource<OrderModel?>> {
        return MutableLiveData<Resource<OrderModel?>>().apply {
            CoroutineScope(Dispatchers.IO).launch {
                postValue(socketService.invoke(UPDATE_ORDER_STATE ,updateOrderStatusModel).map { null })
            }
        }
    }


    fun invokeSendIssueInvoice(it: IssueInvoiceModel): LiveData<Resource<Boolean?>> {
        return MutableLiveData<Resource<Boolean?>>().apply {
            CoroutineScope(Dispatchers.IO).launch {
                postValue(socketService.invoke(ISSUE_INVOICE ,it))
            }
        }
    }

}