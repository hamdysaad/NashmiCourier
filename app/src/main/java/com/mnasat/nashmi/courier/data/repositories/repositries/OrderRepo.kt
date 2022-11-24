package com.mnasat.nashmi.courier.data.repositories.repositries


import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import base.shgardi.basestructure.App
import base.shgardi.basestructure.app_base.auth.ShgardiAuthenticate
import base.shgardi.basestructure.data_layer.BaseRepository
import base.shgardi.basestructure.data_layer.BasicNetworkBoundResource
import com.shgardi.network.NetworkResource
import com.shgardi.network.Status
import base.shgardi.basestructure.domain.usecaes.authentication.RefreshTokenUseCase
import base.shgardi.basestructure.gms_hms.ShgardiLatLng
import base.shgardi.basestructure.gms_hms.ShgardiLatLng
import base.shgardi.basestructure.socket.SocketService
import com.mnasat.nashmi.courier.data.remote.ApiServices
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
import com.shgardi.basecore.App
import com.shgardi.network.NetworkResource
import com.shgardi.socket.SocketService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import retrofit2.Call
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OrderRepo @Inject constructor(
    authenticate: ShgardiAuthenticate,
    app: App,
    private val apiService: ApiServices,
    private val socketService: SocketService
) : BaseRepository(authenticate, app) {


    fun getOrderQueue(request: OrderQueueRequest): LiveData<NetworkResource<Pair<ShgardiLatLng?, MutableList<OrderModel?>?>>> {
        val liveData = MutableLiveData<NetworkResource<Pair<ShgardiLatLng?, MutableList<OrderModel?>?>>>()
        val map = LinkedHashMap<String, Any>()
        map["Location.Latitude"] = request.shgardiLatLng?.latitude ?: 0.0
        map["Location.Longitude"] = request.shgardiLatLng?.longitude ?: 0.0
        map["HighestPrice"] = (request.filter == OrdersFilter.HIGHEST_PRICE)
        object : BasicNetworkBoundResource<MutableList<OrderModel?>?, OrderQueueResponse?>() {
            override fun onResource(resource: NetworkResource<MutableList<OrderModel?>?>) {
                CoroutineScope(Dispatchers.Main).launch {
                    var res = resource
                    if (NetworkResource.status == Status.ERROR)
                        res = NetworkResource.success(null)
                    liveData.setValue(res.map { request.shgardiLatLng to it })
                }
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

    fun invokeOrderUpdateStatus(updateOrderStatusModel: UpdateOrderStatusModel): LiveData<NetworkResource<OrderModel?>> {
        return MutableLiveData<NetworkResource<OrderModel?>>().apply {
            CoroutineScope(Dispatchers.IO).launch {
                postValue(
                    socketService.invoke(UPDATE_ORDER_STATE, updateOrderStatusModel).map { null })
            }
        }
    }


    fun invokeSendIssueInvoice(it: IssueInvoiceModel): LiveData<NetworkResource<Boolean?>> {
        return MutableLiveData<NetworkResource<Boolean?>>().apply {
            CoroutineScope(Dispatchers.IO).launch {
                postValue(socketService.invoke(ISSUE_INVOICE, it))
            }
        }
    }

}