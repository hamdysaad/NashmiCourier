package com.mnasat.nashmi.courier.domain.usecases.rewards

import com.mnasat.nashmi.courier.domain.repositries.FinanceRepository
import com.mnasat.nashmi.courier.presentation.models.rewards.CourierRewardItemUiState
import com.mnasat.nashmi.courier.presentation.models.rewards.mapToRewardUiState
import com.mnasat.nashmi.courier.presentation.reward.RewardStatues
import com.mnasat.nashmi.courier.presentation.reward.RewardTypes
import com.shgardi.basecore.data.IoDispatcher
import com.shgardi.network.NetworkResource
import com.shgardi.network.Status
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GetCourierRewardProgressUseCase @Inject constructor(
    private val repository: FinanceRepository,
    private val rewardPopupVisibilityUseCase: RewardPopupVisibilityUseCase,
    @IoDispatcher private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) {

    val rewardProgressFlowState =
        MutableStateFlow<NetworkResource<CourierRewardItemUiState>>(NetworkResource.empty())

    fun init() {
        CoroutineScope(dispatcher).launch {
            load()
        }
    }

    suspend fun load() {
        withContext(dispatcher) {
            rewardProgressFlowState.value = NetworkResource.loading()
            val result = repository.getCourierRewardProgress()
            rewardProgressFlowState.value = try {
                NetworkResource(
                    status = Status.SUCCESS,
                    data = result.data?.response?.mapToRewardUiState().also {
                        if (it?.status == RewardStatues.IN_PROGRESS.value && it.policyTypeId == RewardTypes.WELCOME.value)
                            it.showNewRewardPopup =
                                rewardPopupVisibilityUseCase.invoke(result.data?.response, dispatcher)
                        if (it?.status == RewardStatues.ACHIEVED.value)
                            it.showAchievedRewardPopup =
                                rewardPopupVisibilityUseCase.invoke(result.data?.response, dispatcher)
                        else if (result.data?.response?.welcomedRewardStatus == RewardStatues.ACHIEVED.value)
                            it?.showAchievedRewardPopup =
                                rewardPopupVisibilityUseCase.invoke(result.data?.response.also { dto ->
                                    dto?.id = result.data?.response!!.welcomedRewardId ?: ""
                                    dto?.status = RewardStatues.ACHIEVED.value
                                }, dispatcher)
                    }
                )
            } catch (e: Exception) {
                NetworkResource.error(e.localizedMessage)
            }
        }
    }

    suspend fun refresh() {
        load()
    }
}