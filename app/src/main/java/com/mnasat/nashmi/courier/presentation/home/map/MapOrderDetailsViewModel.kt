package com.mnasat.nashmi.courier.presentation.home.map

import android.location.Location
import androidx.lifecycle.*
import base.shgardi.basestructure.App_base.WalletValueRes
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.huawei.map_handler.ShgardiLatLng
import base.shgardi.basestructure.wallet.WalletRepo
import com.mnasat.nashmi.courier.domain.models.responses.GetOrdersHitMapResponse
import com.mnasat.nashmi.courier.data.remote.APICallResult
import com.mnasat.nashmi.courier.data.remote.toErrorMessage
import com.mnasat.nashmi.courier.data.source.repositries.MainFragmentRepo
import com.mnasat.nashmi.courier.domain.models.requests.AcceptOrderSocketReq
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.data.source.repositries.OrderRepo
import com.mnasat.nashmi.courier.base.signalr.SignalRService
import com.mnasat.nashmi.courier.presentation.utiles.Parser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MapOrderDetailsViewModel(
    val orderRepo: OrderRepo,
    val walletRepo: WalletRepo,
    val repo : MainFragmentRepo,
    val signalRService: SignalRService) : ViewModel() {


    val currentLocation =  MutableLiveData<Location?>()

    var orderModel: OrderModel? = null

    val getHeatMapLiveData = MutableLiveData<Resource<MutableMap<String, ShgardiLatLng>>>()

    val errorMessage = MutableLiveData<String>()


    //On Order Dissmiss
    val orderDismissedSocket =  signalRService.orderDismissed

    //storeOrderCanceled
    val isStoreCanceled = signalRService.storeOrderCanceled



    //itemAddedToListQueue
   // val orderDeclinedLiveData = signalRService.itemAddedToListQueue

    //removeOrderFromListQueue
    val removedFromQueueLiveData = signalRService.removeOrderFromListQueue

    //addToHitMap
    val addedToHeatMapLiveData =  signalRService.addToHitMap

    //on Receive Order
    private val receivedOrderSocket =  signalRService.receivedOrder

    val receivedOrderLiveData = Transformations.map(receivedOrderSocket){
        orderModel = it
        it
    }


    //get Order details
    val orderDetailsLD  = MutableLiveData<String>()

    val orderDetailsRes = Transformations.switchMap(orderDetailsLD){
        orderRepo.callGerOrderDetails(it)
    }

    /*ON DRIVER ACCEPT ORDER*/
    fun onAcceptOrder(orderModel: OrderModel, isFromQueue: Boolean): LiveData<Resource<String?>> {
       return orderRepo.acceptOrderSocket(AcceptOrderSocketReq(orderModel , isFromQueue))
    }

    fun reset() {
        orderDismissedSocket.value = null
        isStoreCanceled.value = null
        //orderDeclinedLiveData.value = null
        removedFromQueueLiveData.value = null
        addedToHeatMapLiveData.value = null
        receivedOrderSocket.value = null


    }

    fun onDismissOrder() {
        orderModel = null

        orderDismissedSocket.value = null
        isStoreCanceled.value = null
        //orderDeclinedLiveData.value = null
        removedFromQueueLiveData.value = null
        addedToHeatMapLiveData.value = null
        receivedOrderSocket.value = null
    }

    fun getHeatPoint(latitude: Double, longitude: Double) {

        getHeatMapLiveData.value = Resource.loading(null)
        viewModelScope.launch(Dispatchers.Main) {
            when (val response = repo.getHeatPoint(latitude, longitude)) {
                is APICallResult.Success<*> -> {
                    val ordersHitMapResponse = response.data as GetOrdersHitMapResponse
                    if (ordersHitMapResponse.response == null)
                        return@launch

                    val ordersPoints = Parser.getListOfOrdersHitMap(ordersHitMapResponse)
                    if (ordersPoints.isEmpty())
                        return@launch

                    getHeatMapLiveData.postValue(Resource.success(ordersPoints))
                }

                is APICallResult.Error<*> -> {
                    getHeatMapLiveData.postValue(Resource.error(response.toErrorMessage().toString()))
                }
            }
        }
    }


    fun getOrderDetails(id: String) {
        orderDetailsLD.value = id
    }

    fun callGetWallet(): LiveData<Resource<WalletValueRes?>> {
        return walletRepo.getWalletValue()
    }

}