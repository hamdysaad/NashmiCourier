package com.mnasat.nashmi.courier.presentation.orderdetails

import android.os.CountDownTimer
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.wallet.WalletRepo
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.data.repositories.orders.OrdersRepository
import com.mnasat.nashmi.courier.domain.models.requests.AcceptOrderSocketReq
import com.mnasat.nashmi.courier.domain.models.responses.GeneralConfig
import com.mnasat.nashmi.courier.domain.models.responses.OrderDetailsResponse
import com.mnasat.nashmi.courier.domain.usecases.orders.GetOrderDetails
import com.mnasat.nashmi.courier.domain.usecases.orders.GetOrdersQueueUseCase
import com.mnasat.nashmi.courier.domain.usecases.orders.GetRunningOrdersUseCase
import com.mnasat.nashmi.courier.presentation.models.*
import com.mnasat.nashmi.courier.presentation.utiles.*
import com.mnasat.nashmi.courier.presentation.utiles.OrderType
import com.mnasat.nashmi.courier.socket.CourierSocket
import com.shgardi.network.DataLayerError
import com.shgardi.network.NetworkResource
import com.shgardi.network.Status
import com.shgardi.network.deferred.CallDeferedDataLayer
import com.shgardi.socket.SocketService
import com.shgardi.socket.usecases.SocketErrorListenerUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import retrofit2.Response
import timber.log.Timber
import javax.inject.Inject
import kotlin.collections.set

@HiltViewModel
class OrderDetailsViewModel @Inject constructor(
    val orderRepo: OrdersRepository,
    val getOrderDetails: GetOrderDetails,
    private val walletRepo: WalletRepo,
    val courierSocket: CourierSocket,
    private val socketErrorListenerUseCase: SocketErrorListenerUseCase,
    private val socketService: SocketService,
    private val getRunningOrdersUseCase: GetRunningOrdersUseCase,
    private val getOrderPanelUseCase: GetOrdersQueueUseCase
) : ViewModel() {

    private val orderDetailsRequest = MutableLiveData<String?>()
    val orderDetailsResult = MutableLiveData<NetworkResource<OrderModel>>()
    val canAcceptOrderLiveData = SingleLiveEvent<NetworkResource<Int>>()
    val orderAcceptedLiveData = SingleLiveEvent<NetworkResource<String>>()
    val socketErrorLiveData = SingleLiveEvent<String?>()
    var isSocketResponse: Boolean = false


    //storeOrderCanceled
    val isStoreCanceled = courierSocket.storeOrderCanceled.asLiveData()

    // close by system
    var closeOrderBySystem = courierSocket.closeOrderBySystem.asLiveData()

    var orderedCanceled = courierSocket.orderedCanceled.asLiveData()

    var orderedRemovedFromQueue = courierSocket.removeOrderFromListQueue.asLiveData()

    var orderDismissed = courierSocket.orderDismissed.asLiveData()

    var driverAcceptedOrder = courierSocket.driverAcceptedOrder.asLiveData()

    fun fetchOrder(orderId: String) {
        orderDetailsRequest.value = orderId
    }

    var orderDetails: OrderModel? = null

    fun getOrderDetails(orderId: String) {
        orderDetailsResult.postValue(NetworkResource.loading(null))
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
                orderDetailsResult.postValue(NetworkResource.success(data = order))
            }

            override fun onError(messageError: DataLayerError) {
            }

            override fun onFetchErrorFromBody(errorBody: String?): String? {
                // Log.d("errorBody", errorBody.toString())
                val infoObject = JSONObject(errorBody)
                val message = infoObject.getString("message")
                orderDetailsResult.postValue(NetworkResource.error(message))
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
        canAcceptOrderLiveData.postValue(NetworkResource.loading(null))
        runBlocking {
            val orderDetails = orderDetails
            if (orderDetails == null) {
                canAcceptOrderLiveData.postValue(NetworkResource.error(null))
                return@runBlocking
            }

            val generalConfig = GeneralConfig.instance
            val courierBalanceLimitToAcceptOrder =
                generalConfig?.getCourierBalanceLimitToAcceptOrder() ?: 0
            val canAcceptOnlineWithNegativeBalance =
                generalConfig?.getCanAcceptOnlineWithNegativeBalance() ?: true
            val isOnline = orderDetails.isPaymentOnline()

            if (canAcceptOnlineWithNegativeBalance && isOnline) {
                //accept
                acceptOrderWithSocket(orderDetails)
                return@runBlocking
            }

            walletRepo.getWalletValue().observeForever {
                if (it.status == Status.SUCCESS) {
                    if (it.data?.response?.balance != null) {
                        val balance = it.data?.response?.balance?.toFloat() ?: 0f
                        if ((balance < courierBalanceLimitToAcceptOrder.toFloat()))
                            canAcceptOrderLiveData.postValue(NetworkResource.error(R.string.cant_accept_for_wallet))
                        else {
                            startTimer()
                            acceptOrderWithSocket(orderDetails)
                        }
                    } else
                        canAcceptOrderLiveData.postValue(NetworkResource.error(null))
                } else if (it.status == Status.ERROR)
                    canAcceptOrderLiveData.postValue(NetworkResource.error(null))
            }
        }

        driverAcceptedOrder.observeForever {
            it ?: return@observeForever
            isSocketResponse = true
            orderAcceptedLiveData.postValue(NetworkResource(Status.SUCCESS, orderDetails?.id))
        }

        socketErrorListenerUseCase.subscribe {
            isSocketResponse = true
            socketErrorLiveData.postValue(it?.getMessage())
        }
    }

    private fun acceptOrderWithSocket(orderDetails: OrderModel) {
        orderRepo.acceptOrderSocket(AcceptOrderSocketReq(orderDetails, true)) { errorMessage ->
            orderAcceptedLiveData.postValue(NetworkResource.error(errorMessage))
        }
    }

    private fun startTimer() {
        object : CountDownTimer(1000 * 2000L, 1000) {
            override fun onTick(p0: Long) {
                Timber.e("onTick p0 = $p0")
                if (isSocketResponse)
                    this.cancel()
            }

            override fun onFinish() {
                if (isSocketResponse)
                    this.cancel()
                else
                    orderAcceptedLiveData.postValue(
                        NetworkResource(
                            Status.SUCCESS,
                            orderDetails?.id
                        )
                    )
            }
        }.start()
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
        val finalList = mutableListOf<ItemModel>()
        itemsModel?.additions?.let { finalList.addAll(it) }
        itemsModel?.options?.let { finalList.addAll(it) }
        return finalList
    }

    fun dismissOrder(orderId: String?) {
        viewModelScope.launch(Dispatchers.IO) {
            socketService.invoke(DECLINE_ORDER, DeclineOrderModel(orderId))
        }
    }

    fun refreshCurrentOrders() {
        getOrderPanelUseCase.refresh()
        getRunningOrdersUseCase.refresh()
    }
}