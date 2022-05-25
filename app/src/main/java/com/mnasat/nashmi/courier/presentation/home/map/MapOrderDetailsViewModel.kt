package com.mnasat.nashmi.courier.presentation.home.map

import android.location.Location
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.huawei.map_handler.ShgardiLatLng
import com.mnasat.nashmi.courier.data.remote.APICallResult
import com.mnasat.nashmi.courier.data.remote.toErrorMessage
import com.mnasat.nashmi.courier.data.repositories.repositries.MainFragmentRepo
import com.mnasat.nashmi.courier.domain.models.responses.GetOrdersHitMapResponse
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.utiles.Parser
import com.mnasat.nashmi.courier.socket.CourierSocket
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MapOrderDetailsViewModel(
    private val repo: MainFragmentRepo,
    private val courierSignalRService: CourierSocket,
) : ViewModel() {

    var currentLatLng: ShgardiLatLng? = null
    var orderModel: OrderModel? = null
    val getHeatMapLiveData = MutableLiveData<Resource<MutableMap<String, ShgardiLatLng>>>()
    val errorMessage = MutableLiveData<String>()

    //addToHitMap
    val addedToHeatMapLiveData = courierSignalRService.addToHitMap.asLiveData()

    //get Order details
    val orderDetailsLD = MutableLiveData<String>()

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
                    getHeatMapLiveData.postValue(
                        Resource.error(
                            response.toErrorMessage().toString()
                        )
                    )
                }
            }
        }
    }

    fun getOrderDetails(id: String) {
        orderDetailsLD.value = id
    }
}