package com.mnasat.nashmi.courier.presentation.finance.loyalty.view_models

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.badges.BadgeItemModel
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.my_points.LoyaltyPointsModel
import com.mnasat.nashmi.courier.domain.finance.loyalty.use_case.BadgesUseCase
import com.mnasat.nashmi.courier.domain.finance.loyalty.use_case.GetMyPointsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class MyPointsViewModel(
    private val myPointsUseCase: GetMyPointsUseCase,
    private val badgesUseCase: BadgesUseCase,
) : ViewModel() {

    private val _myPointsFlowState =
        MutableStateFlow<Resource<LoyaltyPointsModel>>(Resource.empty())
    val myPointsFlowState = _myPointsFlowState

    private val _badgesFlowState =
        MutableStateFlow<Resource<List<BadgeItemModel>>>(Resource.empty())
    val badgesFlowState = _badgesFlowState

    var needToRefreshPoint = false

    fun getMyPoints() {
        if (_myPointsFlowState.value.data != null && !needToRefreshPoint) {
            _myPointsFlowState.value = _myPointsFlowState.value
            return
        }
        myPointsUseCase()
            .onEach { result ->
                _myPointsFlowState.value = result
                needToRefreshPoint = false
            }
            .launchIn(viewModelScope)
    }

    fun getBadges() {
        badgesUseCase()
            .onEach { result ->
                _badgesFlowState.value = result
            }
            .launchIn(viewModelScope)
    }

}
