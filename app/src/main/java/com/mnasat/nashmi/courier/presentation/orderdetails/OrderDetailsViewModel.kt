package com.mnasat.nashmi.courier.presentation.orderdetails

import android.os.Build
import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Transformations
import androidx.lifecycle.ViewModel
import base.shgardi.basestructure.data_layer.DataLayerError
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.remote.deferred.CallDeferedDataLayer
import com.mnasat.nashmi.courier.data.source.repositries.OrderRepo
import com.mnasat.nashmi.courier.domain.models.responses.OrderDetailsResponse
import com.mnasat.nashmi.courier.domain.models.responses.OrderPaymentInfo
import com.mnasat.nashmi.courier.domain.usecases.orders.GetOrderDetails
import com.mnasat.nashmi.courier.presentation.models.*
import com.mnasat.nashmi.courier.presentation.utiles.OrderType
import com.mnasat.nashmi.courier.presentation.utiles.handleImageUrl
import kotlinx.coroutines.Deferred
import retrofit2.Response
import java.util.stream.Collectors
import java.util.stream.Stream

class OrderDetailsViewModel(val orderRepo: OrderRepo, val getOrderDetails: GetOrderDetails) :
    ViewModel() {


    val orderDetailsRequest = MutableLiveData<String>()
    val orderDetailsResult = MutableLiveData<Resource<OrderModel>>()

    val orderDetailsRes = Transformations.switchMap(orderDetailsRequest) {
        orderRepo.callGerOrderDetails(it)
    }

    fun fetchOrder(orderId: String) {
        orderDetailsRequest.value = orderId
    }

    fun getOrderModel(): OrderModel? {
        return orderDetailsRes.value?.data
    }

    fun getOrderDetails(orderId: String) {

        object : CallDeferedDataLayer<OrderDetailsResponse?>() {
            override fun fetchData(): Deferred<Response<OrderDetailsResponse?>> {
                val map = HashMap<String, Any>()
                map["orderId"] = orderId
                return getOrderDetails.invoke(orderId)
            }

            override fun onFetchSuccess(response: OrderDetailsResponse?) {
                val order = response?.response?.order
                order?.orderPaymentInfo = OrderPaymentInfo(order?.paymentType,order?.orderType,order?.estimatingOrderPrice, order?.deliveryFee?.toFloat(),order?.isPaid!!,
                    order.finalTotal?.toFloat(),0f)
                orderDetailsResult.postValue(Resource.success(data =order))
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

        orderModel.items = orderModel.items?.filter { it.isExtra == false }
        orderModel.extraItems = orderModel.items?.filter { it.isExtra == true }

        if (orderModel.orderType == OrderType.FOOD.type)
            orderModel.itemWithAdditionsList = getCustomItems(orderModel.items)

    }


    private fun getCustomItems(items: List<OrderItemModel>?): List<CustomItemHandler> {
        val mainList = mutableListOf<CustomItemHandler>()
        items?.forEach { item ->
            val itemsModel: ItemDetailsModel? = item.itemDetailsModel
            mainList.add(
                CustomItemHandler(
                    additions = mergeAdditionsWithOptions(itemsModel) as MutableList<ItemModel>?,
                    removals = itemsModel?.removes,
                    note = item.note,
                    itemName = itemsModel?.info?.getName(),
                    quantity = item.quantity,
                    sandwichPrice = itemsModel?.skus?.get(0)?.price,
                    totalPrice = itemsModel?.price,
                    image = handleImageUrl(item.imageUrl),
                    sandSize = itemsModel?.skus?.get(0)?.localizedName?.getName()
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

}