package com.mnasat.nashmi.courier.domain.usecases.orders

import base.shgardi.basestructure.app_base.auth.ShgardiAuthenticate
import com.mnasat.nashmi.courier.data.repositories.repositries.OrderRepo
import com.mnasat.nashmi.courier.domain.models.responses.RunningOrdersResponse
import com.shgardi.network.NetworkResource
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GetRunningOrdersUseCase @Inject constructor(private val authenticate: ShgardiAuthenticate , private val repo: OrderRepo) {

    private val _currentOrdersState = MutableStateFlow<NetworkResource<List<RunningOrdersResponse>>>(NetworkResource.loading())
    val currentOrdersState : StateFlow<NetworkResource<List<RunningOrdersResponse>>> = _currentOrdersState

    init {
        initRunningOrders()
    }

    private fun initRunningOrders() {
        authenticate.getOnAuthenticatedAbservable().observeForever {
            if(it.isLoggedIn)
                loadRunningOrders()
            else
                _currentOrdersState.value = NetworkResource.empty()
        }
    }

    private fun loadRunningOrders() {
        CoroutineScope(Dispatchers.Default).launch {
            _currentOrdersState.value = NetworkResource.loading()
            _currentOrdersState.value = repo.getRunningOrders().map { it?.response?.filterNotNull() ?: emptyList() }
        }
    }

    fun refresh() = loadRunningOrders()

}