package com.mnasat.nashmi.courier.presentation.customerProfile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.mnasat.nashmi.courier.clean.domain.useCases.reating.GetUserReviewsUseCase
import com.mnasat.nashmi.courier.domain.models.responses.GetUserReviewsResponse
import kotlinx.coroutines.flow.Flow

class RateViewModel(private val getUserReviewsUseCase : GetUserReviewsUseCase) : ViewModel() {

    fun getUserReviews(userId:String): Flow<PagingData<GetUserReviewsResponse.ReviewItemEntity>> {
        return getUserReviewsUseCase.getAllReviews(userId).cachedIn(viewModelScope)
    }

}