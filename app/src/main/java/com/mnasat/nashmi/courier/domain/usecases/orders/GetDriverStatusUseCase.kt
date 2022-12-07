package com.mnasat.nashmi.courier.domain.usecases.orders

import base.shgardi.basestructure.app_base.auth.ShgardiAuthenticate
import com.mnasat.nashmi.courier.data.models.responses.DriverStatusResponse
import com.mnasat.nashmi.courier.data.repositories.profile.CourierProfileRelatedRepository
import com.mnasat.nashmi.courier.data.repositories.repositries.OrderRepo
import com.mnasat.nashmi.courier.domain.models.requests.OrderQueueRequest
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.shgardi.network.NetworkResource
import com.shgardi.shgardimap.ShgardiMapLatLng
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GetDriverStatusUseCase @Inject constructor(private val authenticate: ShgardiAuthenticate, private val repo: CourierProfileRelatedRepository) {


    private var filter: Int? = null
    private var location: ShgardiMapLatLng? = null
    private val _currentOrdersState = MutableStateFlow<NetworkResource<List<OrderModel>>>(NetworkResource.loading())
    private val currentOrdersState : StateFlow<NetworkResource<List<OrderModel>>> = _currentOrdersState


    suspend operator fun invoke(): NetworkResource<DriverStatusResponse.DriverStatus> {
      return repo.getDriverStatus()
    }



}