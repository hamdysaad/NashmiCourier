package com.mnasat.nashmi.courier.presentation.finance.loyalty.view_models

import androidx.lifecycle.LifecycleCoroutineScope
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import com.shgardi.network.NetworkResource
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.badges.BadgeItemModel
import com.mnasat.nashmi.courier.domain.finance.loyalty.entity.my_points.LoyaltyPointsModel
import com.mnasat.nashmi.courier.domain.finance.loyalty.use_case.BadgesUseCase
import com.mnasat.nashmi.courier.domain.finance.loyalty.use_case.GetAvailablePointsUseCase
import com.mnasat.nashmi.courier.domain.finance.loyalty.use_case.GetExpiredPointsUseCase
import com.mnasat.nashmi.courier.domain.finance.loyalty.use_case.GetMyPointsUseCase
import com.mnasat.nashmi.courier.presentation.finance.loyalty.points_history.ui_state.PointsHistoryListMainUiState
import com.mnasat.nashmi.courier.domain.finance.loyalty.use_case.GetUsedPointsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MyPointsViewModel @Inject constructor(
    private val myPointsUseCase: GetMyPointsUseCase,
    private val badgesUseCase: BadgesUseCase,
    private val availablePointsUseCase: GetAvailablePointsUseCase,
    private val usedPointsUseCase: GetUsedPointsUseCase,
    private val expiredPointsUseCase: GetExpiredPointsUseCase


) : ViewModel() {
    var loyaltyPointsModel = LoyaltyPointsModel()
    private val _myPointsFlowState =
        MutableStateFlow<Resource<LoyaltyPointsModel>>(NetworkResource.empty())
    val myPointsFlowState = _myPointsFlowState

    private val _badgesFlowState =
        MutableStateFlow<Resource<List<BadgeItemModel>>>(NetworkResource.empty())
    val badgesFlowState = _badgesFlowState

    // Points history
    private val _pointsHistoryResponse =
        MutableStateFlow<PagingData<PointsHistoryListMainUiState>>(PagingData.empty())
    val pointsHistoryResponse = _pointsHistoryResponse

    // Points Expired history
    private val _pointsUsedHistoryResponse =
        MutableStateFlow<PagingData<PointsHistoryListMainUiState>>(PagingData.empty())
    val pointsUsedHistoryResponse = _pointsUsedHistoryResponse

    // Points Expired history
    private val _pointsExpiredHistoryResponse =
        MutableStateFlow<PagingData<PointsHistoryListMainUiState>>(PagingData.empty())
    val pointsExpiredHistoryResponse = _pointsExpiredHistoryResponse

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

    fun getMyAvailablePoints(lifecycleScope: CoroutineScope) {
        viewModelScope.launch(Dispatchers.IO) {
            availablePointsUseCase.invoke(Dispatchers.IO, lifecycleScope)
                .collect { result ->
                    _pointsHistoryResponse.value = result
                }
        }
    }

    fun getUsedPoints(lifecycleScope: CoroutineScope) {
        viewModelScope.launch(Dispatchers.IO) {
            usedPointsUseCase.invoke(Dispatchers.IO, lifecycleScope)
                .collectLatest { result ->
                    _pointsUsedHistoryResponse.value = result
                }
        }
    }

    fun getExpiredPoints(lifecycleScope: CoroutineScope) {
        viewModelScope.launch(Dispatchers.IO) {
            expiredPointsUseCase.invoke(Dispatchers.IO, lifecycleScope)
                .collect { result ->
                    _pointsExpiredHistoryResponse.value = result
                }
        }
    }
}
