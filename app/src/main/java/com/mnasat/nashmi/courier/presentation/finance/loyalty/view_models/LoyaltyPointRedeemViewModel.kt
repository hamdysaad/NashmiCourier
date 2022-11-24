package com.mnasat.nashmi.courier.presentation.finance.loyalty.view_models

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shgardi.network.NetworkResource
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.redeempoint.LoyaltySegmentsModel
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.redeempoint.RedeemOptionsModel
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.redeempoint.RedeemPointModel
import com.mnasat.nashmi.courier.domain.finance.loyalty.use_case.GetRedeemOptionsUseCase
import com.mnasat.nashmi.courier.domain.finance.loyalty.use_case.RedeemPointsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject

@HiltViewModel
class LoyaltyPointRedeemViewModel @Inject constructor(
    private val redeemPointsUseCase: RedeemPointsUseCase,
    private val getRedeemOptionsUseCase: GetRedeemOptionsUseCase,

    ) : ViewModel() {


    val redeemFlowState =
        MutableStateFlow<Resource<RedeemPointModel>>(NetworkResource.empty())

    val pointsSegmentsFlowState =
        MutableStateFlow<Resource<List<RedeemOptionsModel>?>>(NetworkResource.empty())


    fun redeemPoints(segmentId: String, userPhone: String? = null) {
        redeemPointsUseCase.invoke(segmentId, userPhone, Dispatchers.IO).onEach {
            redeemFlowState.emit(it)
        }.launchIn(viewModelScope)
    }

    fun getPointsSegments(pointsCount: String) {
        getRedeemOptionsUseCase.invoke(pointsCount).onEach {
            pointsSegmentsFlowState.emit(it)
        }.launchIn(viewModelScope)
    }

}