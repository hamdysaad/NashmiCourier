package com.mnasat.nashmi.courier.presentation.orderdetails

import android.os.Build
import android.os.CountDownTimer
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import base.shgardi.basestructure.data_layer.ContextProviders
import base.shgardi.basestructure.data_layer.DataLayerError
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import base.shgardi.basestructure.data_layer.remote.deferred.CallDeferedDataLayer
import base.shgardi.basestructure.wallet.WalletRepo
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.base.signalr.CourierSignalRService
import com.mnasat.nashmi.courier.base.signalr.SocketBoundResource
import com.mnasat.nashmi.courier.data.repositories.repositries.OrderRepo
import com.mnasat.nashmi.courier.domain.models.requests.AcceptOrderSocketReq
import com.mnasat.nashmi.courier.domain.models.responses.AcceptOrderModel
import com.mnasat.nashmi.courier.domain.models.responses.GeneralConfig
import com.mnasat.nashmi.courier.domain.models.responses.OrderDetailsResponse
import com.mnasat.nashmi.courier.domain.usecases.orders.GetOrderDetails
import com.mnasat.nashmi.courier.presentation.models.*
import com.mnasat.nashmi.courier.presentation.utiles.*
import com.mnasat.nashmi.courier.presentation.utiles.OrderType
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import retrofit2.Response
import timber.log.Timber
import java.util.stream.Collectors
import java.util.stream.Stream

class OrderDetailsViewModel(
        val orderRepo: OrderRepo,
        val getOrderDetails: GetOrderDetails,
        private val walletRepo: WalletRepo,
        val courierSignalRService: CourierSignalRService,
        val contextProviders: ContextProviders
) : ViewModel() {

    val orderDetailsRequest = MutableLiveData<String?>()
    val orderDetailsResult = MutableLiveData<Resource<OrderModel>>()
    val canAcceptOrderLiveData = SingleLiveEvent<Resource<Int>>()
    val orderAcceptedLiveData = SingleLiveEvent<Resource<String>>()
    val socketErrorLiveData = SingleLiveEvent<String>()
    var isSocketResponse: Boolean = false


    //On Order Dismiss
    val orderDismissedSocket = courierSignalRService.orderDismissed.asLiveData()

    //storeOrderCanceled
    val isStoreCanceled = courierSignalRService.storeOrderCanceled.asLiveData()

    // close by system
    var closeOrderBySystem = courierSignalRService.closeOrderBySystem.asLiveData()

    var orderedCanceled= courierSignalRService.orderedCanceled.asLiveData()

    var driverAcceptedOrder = courierSignalRService.driverAcceptedOrder.asLiveData()

    fun fetchOrder(orderId: String) {
        orderDetailsRequest.value = orderId
    }

    var orderDetails: OrderModel? = null

    fun getOrderDetails(orderId: String) {
        orderDetailsResult.postValue(Resource.loading(null))
        object : CallDeferedDataLayer<OrderDetailsResponse?>() {
            override fun fetchData(): Deferred<Response<OrderDetailsResponse?>> {
                val map = HashMap<String, Any>()
                map["orderId"] = orderId
                return getOrderDetails.invoke(orderId)
            }

            override fun onFetchSuccess(response: OrderDetailsResponse?) {
                val order = response?.response?.order
                orderDetails = order
                order?.orderPaymentInfo = order?.getOrderPaymentInfo(false)
                order?.let { initOrderItems(it) }
                orderDetailsResult.postValue(Resource.success(data = order))
            }

            override fun onError(messageError: DataLayerError) {
            }

            override fun onFetchErrorFromBody(errorBody: String?): String? {
               // Log.d("errorBody", errorBody.toString())
                val infoObject = JSONObject(errorBody)
                val message =  infoObject.getString("message")
                orderDetailsResult.postValue(Resource.error(message))
                return super.onFetchErrorFromBody(errorBody)
            }
        }
    }


    private fun initOrderItems(orderModel: OrderModel) {
        if (orderModel.items.isNullOrEmpty())
            return

        orderModel.extraItems = orderModel.items?.filter { it.isExtra == true }
        orderModel.items = orderModel.items?.filter { it.isExtra == false }

        orderModel.items?.forEach {
            it.itemDetailsModel = Parser.parseItemDetails(
                it.itemDetail
                    ?: ""
            )
        }

        if (orderModel.orderType == OrderType.FOOD.type)
            orderModel.orderItemWithAdditionsList = getCustomItems(orderModel.items)

    }

    /*ON DRIVER ACCEPT ORDER*/
    fun onAcceptOrder() {
        isSocketResponse = false
        socketErrorLiveData.postValue(null)
        canAcceptOrderLiveData.postValue(Resource.loading(null))
        runBlocking {

            val orderDetails  = orderDetails
            if(orderDetails == null){
                canAcceptOrderLiveData.postValue(Resource.error(null))
                return@runBlocking
            }

        //    orderRepo.acceptOrderSocket(AcceptOrderSocketReq(orderDetails, true))

            walletRepo.getWalletValue().observeForever {
                if (it.status == Status.SUCCESS) {
                    if (it.data?.response?.balance != null) {
                        val courierBalanceLimitToAcceptOrder = GeneralConfig.instance?.getCourierBalanceLimitToAcceptOrder() ?: 0
                        if ((it.data?.response?.balance?.toFloat() ?: 0f) < courierBalanceLimitToAcceptOrder.toFloat())
                            canAcceptOrderLiveData.postValue(Resource.error(R.string.cant_accept_for_wallet))
                        else  {
                            startTimer()
                            orderRepo.acceptOrderSocket(AcceptOrderSocketReq(orderDetails, true)){errorMessage->
                                orderAcceptedLiveData.postValue(Resource.error(errorMessage))
                            }
                        }
                    } else
                        canAcceptOrderLiveData.postValue(Resource.error(null))
                } else if (it.status == Status.ERROR)
                    canAcceptOrderLiveData.postValue(Resource.error(null))
            }
        }

        driverAcceptedOrder.observeForever {
            it ?: return@observeForever
            isSocketResponse = true
            orderAcceptedLiveData.postValue(Resource(Status.SUCCESS, orderDetails?.id))
        }

        courierSignalRService.socketErrorHandler.asLiveData().observeForever {
            isSocketResponse = true
            socketErrorLiveData.postValue(it)
        }
    }


    private fun startTimer() {
        object : CountDownTimer(1000 * 2000, 1000) {
            override fun onTick(p0: Long) {
                Timber.e("onTick p0 = $p0")
                if (isSocketResponse)
                    this.cancel()
            }

            override fun onFinish() {
                if (isSocketResponse)
                    this.cancel()
                else
                    orderAcceptedLiveData.postValue(Resource(Status.SUCCESS, orderDetails?.id))
            }
        }.start()
    }


    fun acceptOrderSocket(
        req: AcceptOrderSocketReq,
        orderAccepted: MutableLiveData<Resource<String>>
    ) {
        object : SocketBoundResource<String?>(contextProviders, courierSignalRService) {
            override fun onInvokeSuccess(data: String?) {
                Timber.e("onInvokeSuccess ${getEvent()}")
            }

            override fun onInvokeError(it: String?) {
                orderAccepted.postValue(Resource.error(it))
                Timber.e("it")
            }

            override fun getParameter(): Any = AcceptOrderModel().apply {
                orderId = req.orderModel.id
            }

            override fun getEvent(): String = ACCEPT_ORDER_FROM_LIST_QUEUE
        }

    }

    private fun getCustomItems(items: List<OrderItemModel>?): List<CustomOrderItemHandler> {
        val mainList = mutableListOf<CustomOrderItemHandler>()
        items?.forEach { item ->
            val itemsModel: ItemDetailsModel? = item.itemDetailsModel
            itemsModel ?: return emptyList()
            mainList.add(
                CustomOrderItemHandler(
                    additions = mergeAdditionsWithOptions(itemsModel) as MutableList<ItemModel>?,
                    removals = itemsModel.removes,
                    note = item.note,
                    itemName = itemsModel.info?.getName(),
                    quantity = item.quantity,
                    sandwichPrice = itemsModel.skus?.get(0)?.price,
                    totalPrice = itemsModel.price,
                    image = handleImageUrl(item.imageUrl),
                    sandSize = itemsModel.skus?.get(0)?.localizedName?.getName()
                )
            )
        }
        return mainList
    }

    private fun mergeAdditionsWithOptions(itemsModel: ItemDetailsModel?): List<ItemModel>? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            Stream.concat(itemsModel?.additions?.stream(), itemsModel?.options?.stream())
                .collect(Collectors.toList())
        } else {
            val finalList = mutableListOf<ItemModel>()
            itemsModel?.additions?.let { finalList.addAll(it) }
            itemsModel?.options?.let { finalList.addAll(it) }
            finalList
        }
    }


   /* override fun onCleared() {
        super.onCleared()
        driverAcceptedOrder.value = null
        signalRService.driverAcceptedOrder.value = null
        signalRService.socketErrorHandler.value = null
    }*/
}