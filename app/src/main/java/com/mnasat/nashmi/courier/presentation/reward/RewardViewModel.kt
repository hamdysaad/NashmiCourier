package com.mnasat.nashmi.courier.presentation.reward

import androidx.lifecycle.viewModelScope
import com.shgardi.network.NetworkResource
import com.mnasat.nashmi.courier.domain.usecases.rewards.GetCourierRewardProgressUseCase
import com.mnasat.nashmi.courier.domain.usecases.rewards.GetCourierRewardsUseCase
import com.mnasat.nashmi.courier.presentation.base.BaseViewModel
import com.mnasat.nashmi.courier.presentation.models.rewards.CourierRewardItemUiState
import com.mnasat.nashmi.courier.presentation.utiles.OrderStateEnum
import com.mnasat.nashmi.courier.socket.CourierSocket
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RewardViewModel @Inject constructor(
    private val rewardsUseCaseUseCase: GetCourierRewardsUseCase,
    private val rewardProgressUseCase: GetCourierRewardProgressUseCase,
    val signalRService: CourierSocket
) : BaseViewModel() {

    val rewardListFlowState =
        MutableStateFlow<NetworkResource<List<CourierRewardItemUiState>>>(NetworkResource.empty())

    val rewardProgressFlowState =
        MutableStateFlow<NetworkResource<CourierRewardItemUiState>>(NetworkResource.empty())

    init {
        getRewardProgress()
        viewModelScope.launch {
            signalRService.orderStatusUpdated.asSharedFlow().collect {
                if (it?.orderStatus == OrderStateEnum.DELIVERED.status)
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
        rewardProgressUseCase.invoke(Dispatchers.IO).onEach {
            rewardProgressFlowState.emit(it)
        }.launchIn(viewModelScope)
    }
}