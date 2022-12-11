package com.mnasat.nashmi.courier.domain.usecases.orders

import base.shgardi.basestructure.app_base.auth.ShgardiAuthenticate
import base.shgardi.basestructure.gms_hms.ShgardiLatLng
import com.mnasat.nashmi.courier.data.repositories.orders.OrdersRepository
import com.mnasat.nashmi.courier.domain.models.requests.OrderQueueRequest
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.shgardi.network.NetworkResource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GetOrdersQueueUseCase @Inject constructor(private val authenticate: ShgardiAuthenticate, private val repo: OrdersRepository) {


    private var filter: Int? = null
    private var location: ShgardiLatLng? = null
    private val _currentOrdersState = MutableStateFlow<NetworkResource<List<OrderModel>>>(NetworkResource.loading())
    private val currentOrdersState : StateFlow<NetworkResource<List<OrderModel>>> = _currentOrdersState



   suspend fun getOrdersQueue(location: ShgardiLatLng, filter: Int): NetworkResource<List<OrderModel>> {
        this.location = location
        this.filter  = filter
        _currentOrdersState.value = NetworkResource.loading()
        _currentOrdersState.value  = repo.getOrderQueue(OrderQueueRequest(location , filter)).map { it?.response?.filterNotNull() ?: emptyList() }
       return _currentOrdersState.value

    }

    private fun loadOrdersQueue() {
        CoroutineScope(Dispatchers.Default).launch {
            location?.let { filter?.let { it1 -> getOrdersQueue(it, it1) } }
        }
    }

    fun refresh() {
        loadOrdersQueue()
    }


}