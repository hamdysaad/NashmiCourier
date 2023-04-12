package com.mnasat.nashmi.courier.presentation.customerProfile

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.mnasat.nashmi.courier.clean.domain.useCases.reating.GetUserReviewsUseCase
import com.mnasat.nashmi.courier.data.repositories.orders.OrdersRepository
import com.mnasat.nashmi.courier.domain.models.responses.GetUserReviewsResponse
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.shgardi.network.NetworkResource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RateViewModel @Inject constructor(
    private val getUserReviewsUseCase: GetUserReviewsUseCase,
private val repository: OrdersRepository) :
    ViewModel() {


    val orderDetailsLivedata = MutableLiveData<NetworkResource<OrderModel?>>()

    fun getUserReviews(userId: String): Flow<PagingData<GetUserReviewsResponse.ReviewItemEntity>> {
        return getUserReviewsUseCase.getAllReviews(userId).cachedIn(viewModelScope)
    }

    fun getOrderDetails(orderId : String){
        viewModelScope.launch {
            orderDetailsLivedata.postValue(NetworkResource.loading())
            orderDetailsLivedata.postValue(repository.getOrderDetails(orderId))
        }
    }

}