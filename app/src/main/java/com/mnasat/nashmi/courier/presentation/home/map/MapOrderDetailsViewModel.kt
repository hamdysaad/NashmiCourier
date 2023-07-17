package com.mnasat.nashmi.courier.presentation.home.map

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.mnasat.nashmi.courier.data.repositories.repositries.HitMapRepository
import com.mnasat.nashmi.courier.domain.models.responses.GetOrdersHitMapResponse
import com.mnasat.nashmi.courier.domain.usecases.orders.socket.AddToHitMapSocketListener
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.utiles.Parser
import com.mnasat.nashmi.courier.socket.CourierSocket
import com.shgardi.courier.talqa.domain.CheckIsTalqaUseCase
import com.shgardi.network.APICallResult
import com.shgardi.network.NetworkResource
import com.shgardi.network.toErrorMessage
import com.shgardi.polygons.PolygonsLatLng
import com.shgardi.polygons.usecases.GetPolygonsMapAreaUseCase
import com.shgardi.polygons.usecases.GetPolygonsUseCase
import com.shgardi.shgardimap.ShgardiMapLatLng
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MapOrderDetailsViewModel @Inject constructor(
    private val repo: HitMapRepository,
    private val getPolygonsUseCase: GetPolygonsUseCase,
    private val getPolygonsMapAreaUseCase: GetPolygonsMapAreaUseCase,
    private val addToHitMapSocketListener: AddToHitMapSocketListener,
    private val checkIsTalqaUseCase: CheckIsTalqaUseCase
) : ViewModel() {

    var orderModel: OrderModel? = null
    val getHeatMapLiveData = MutableLiveData<NetworkResource<MutableMap<String?, ShgardiMapLatLng>>>()
    val errorMessage = MutableLiveData<String>()

    //addToHitMap
    val addedToHeatMapLiveData =   MutableLiveData<Map<String?, ShgardiMapLatLng>?>()

    //get Order details
    val orderDetailsLD = MutableLiveData<String>()

    private val _polygonsState = MutableStateFlow<NetworkResource<Map<String, List<PolygonsLatLng>>>>(NetworkResource.loading())
    val polygonsState : StateFlow<NetworkResource<Map<String, List<PolygonsLatLng>>>> = _polygonsState

    init {
        initPolygons()
        initHitMapListener()
    }

    private fun initHitMapListener() {
        addToHitMapSocketListener.subscribe{
            addedToHeatMapLiveData.postValue(it)
        }
    }

    private fun initPolygons() {
        viewModelScope.launch {
            getPolygonsUseCase.polygonsFlowState.collectLatest {
                it ?: return@collectLatest
                _polygonsState.value = it.map { getPolygonsMapAreaUseCase.invoke(it)}
            }
        }
    }

    fun getHeatPoint(latitude: Double, longitude: Double) {
        getHeatMapLiveData.value = NetworkResource.loading(null)
        viewModelScope.launch(Dispatchers.IO) {
            val response = repo.getHeatPoint(latitude, longitude)
            val ordersHitMapResponse = response.data ?: return@launch
            val ordersPoints = Parser.getListOfOrdersHitMap(ordersHitMapResponse)
            getHeatMapLiveData.postValue(NetworkResource.success(ordersPoints))
        }
    }

    fun getOrderDetails(id: String) {
        orderDetailsLD.value = id
    }

    suspend fun isTalqa(): Boolean = checkIsTalqaUseCase.invoke()
}