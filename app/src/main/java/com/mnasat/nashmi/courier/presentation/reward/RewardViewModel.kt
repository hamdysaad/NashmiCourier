package com.mnasat.nashmi.courier.presentation.reward

import androidx.lifecycle.viewModelScope
import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.data_layer.Resource
import com.mnasat.nashmi.courier.base.signalr.CourierSignalRService
import com.mnasat.nashmi.courier.domain.usecases.rewards.GetCourierRewardProgress
import com.mnasat.nashmi.courier.domain.usecases.rewards.GetCourierRewardsUseCase
import com.mnasat.nashmi.courier.presentation.base.BaseViewModel
import com.mnasat.nashmi.courier.presentation.models.rewards.CourierRewardItemUiState
import com.mnasat.nashmi.courier.presentation.utiles.OrderStateEnum
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class RewardViewModel(
    private val rewardsUseCaseUseCase: GetCourierRewardsUseCase,
    val rewardProgress: GetCourierRewardProgress,
    val signalRService: CourierSignalRService,
    val profile: ProfilePref
) : BaseViewModel() {

    val rewardListFlowState =
        MutableStateFlow<Resource<List<CourierRewardItemUiState>>>(Resource.empty())

    val rewardProgressFlowState =
        MutableStateFlow<Resource<CourierRewardItemUiState>>(Resource.empty())


    init {
        viewModelScope.launch {
            signalRService.orderStatusUpdated.asSharedFlow().collect {
                if (it.data?.orderStatus == OrderStateEnum.DELIVERED.status)
                    getRewardProgress()
            }
        }
    }

    fun getRewardsList() {
        rewardsUseCaseUseCase.invoke(Dispatchers.IO).onEach {
            rewardListFlowState.emit(it)
        }.launchIn(viewModelScope)

    }


    fun getRewardProgress() {
        rewardProgress.invoke(Dispatchers.IO).onEach {
            rewardProgressFlowState.emit(it)
        }.launchIn(viewModelScope)
    }
}