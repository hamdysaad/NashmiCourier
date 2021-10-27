package com.mnasat.nashmi.courier.presentation.orderdetails

import android.os.Build
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Transformations
import androidx.lifecycle.ViewModel
import base.shgardi.basestructure.App_base.WalletValueRes
import base.shgardi.basestructure.data_layer.DataLayerError
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.remote.deferred.CallDeferedDataLayer
import base.shgardi.basestructure.wallet.WalletRepo
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.base.signalr.SignalRService
import com.mnasat.nashmi.courier.data.source.repositries.OrderRepo
import com.mnasat.nashmi.courier.domain.models.requests.AcceptOrderSocketReq
import com.mnasat.nashmi.courier.domain.models.responses.OrderDetailsResponse
import com.mnasat.nashmi.courier.domain.usecases.orders.GetOrderDetails
import com.mnasat.nashmi.courier.presentation.models.*
import com.mnasat.nashmi.courier.presentation.utiles.OrderType
import com.mnasat.nashmi.courier.presentation.utiles.Parser
import com.mnasat.nashmi.courier.presentation.utiles.handleImageUrl
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.runBlocking
import okhttp3.internal.wait
import retrofit2.Response
import java.util.stream.Collectors
import java.util.stream.Stream

class OrderDetailsViewModel(
    val orderRepo: OrderRepo,
    val getOrderDetails: GetOrderDetails,
    private val walletRepo: WalletRepo,
    signalRService: SignalRService
) :
    ViewModel() {


    val orderDetailsRequest = MutableLiveData<String>()
    val orderDetailsResult = MutableLiveData<Resource<OrderModel>>()
    val canAcceptOrder = MutableLiveData<Resource<Boolean>>()
    val orderAccepted = MutableLiveData<Resource<Boolean>>()


    //On Order Dismiss
    val orderDismissedSocket = signalRService.orderDismissed

    //storeOrderCanceled
    val isStoreCanceled = signalRService.storeOrderCanceled

    // close by system
    var closeOrderBySystem = signalRService.closeOrderBySystem

    var orderedCanceled = signalRService.orderedCanceled



    val orderDetailsRes = Transformations.switchMap(orderDetailsRequest) {
        orderRepo.callGerOrderDetails(it)
    }

    fun fetchOrder(orderId: String) {
        orderDetailsRequest.value = orderId
    }

    fun getOrderModel(): OrderModel? {
        return orderDetailsRes.value?.data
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

            override fun onError(messageError: DataLayerError?) {
                Log.d("dfa", messageError.toString())
                orderDetailsResult.postValue(Resource.error(messageError.toString()))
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
    fun onAcceptOrder(): LiveData<Resource<String?>>? {

        var walletValue : Float
        runBlocking {
            walletValue  =  walletRepo.getWalletValue().value?.data?.response?.balance?.toFloat()?: 0f
        }
        return when {
            walletValue <= -100.0f -> {
                canAcceptOrder.postValue(Resource.success(false))
                null
            }
            orderDetails != null -> orderRepo.acceptOrderSocket(
                AcceptOrderSocketReq(
                    orderDetails!!,
                    true
                )
            )
            else -> null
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


    fun getCourierWallet(): WalletValueRes? {
        return walletRepo.getWalletValue().value?.data
    }

}