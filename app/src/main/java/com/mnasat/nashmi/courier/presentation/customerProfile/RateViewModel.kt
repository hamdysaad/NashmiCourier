package com.mnasat.nashmi.courier.presentation.customerProfile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.mnasat.nashmi.courier.clean.domain.useCases.reating.GetUserReviewsUseCase
import com.mnasat.nashmi.courier.domain.models.responses.GetUserReviewsResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

@HiltViewModel
class RateViewModel @Inject constructor(private val getUserReviewsUseCase: GetUserReviewsUseCase) :
    ViewModel() {

    fun getUserReviews(userId: String): Flow<PagingData<GetUserReviewsResponse.ReviewItemEntity>> {
        return getUserReviewsUseCase.getAllReviews(userId).cachedIn(viewModelScope)
    }

}