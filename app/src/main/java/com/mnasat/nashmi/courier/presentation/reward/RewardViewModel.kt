package com.mnasat.nashmi.courier.presentation.reward

import androidx.lifecycle.viewModelScope
import com.mnasat.nashmi.courier.domain.usecases.orders.socket.OrderStatusUpdatedSocketListener
import com.mnasat.nashmi.courier.domain.usecases.rewards.GetCourierRewardProgressUseCase
import com.mnasat.nashmi.courier.domain.usecases.rewards.GetCourierRewardsUseCase
import com.mnasat.nashmi.courier.presentation.base.BaseViewModel
import com.mnasat.nashmi.courier.presentation.models.OrderModel
import com.mnasat.nashmi.courier.presentation.models.rewards.CourierRewardItemUiState
import com.shgardi.network.NetworkResource
import com.shgardi.socket.SocketMethodObserver
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RewardViewModel @Inject constructor(
    private val rewardsUseCaseUseCase: GetCourierRewardsUseCase,
    private val rewardProgressUseCase: GetCourierRewardProgressUseCase,
    private val orderStatusUpdatedSocketListener: OrderStatusUpdatedSocketListener
) : BaseViewModel() {

    private lateinit var orderStatusObserver: SocketMethodObserver<OrderModel?>
    val rewardListFlowState =
        MutableStateFlow<NetworkResource<List<CourierRewardItemUiState>>>(NetworkResource.empty())

    val rewardProgressFlowState = rewardProgressUseCase.rewardProgressFlowState

    private fun initOrderStatusUpdateListener() {
        orderStatusObserver = SocketMethodObserver {
            if (it?.isOrderCompleted() == true) getRewardProgress()
        }
        orderStatusUpdatedSocketListener.subscribe(orderStatusObserver)
    }

    fun initView() {
        initOrderStatusUpdateListener()
    }

    fun onDestroy() {
        if (this::orderStatusObserver.isInitialized)
            orderStatusUpdatedSocketListener.unsubscribe(orderStatusObserver)
    }

    fun getRewardsList() {
        rewardsUseCaseUseCase.invoke(Dispatchers.IO).onEach {
            rewardListFlowState.emit(it)
        }.launchIn(viewModelScope)

    }


    fun getRewardProgress() {
        viewModelScope.launch {
            rewardProgressUseCase.refresh()
        }
    }
}