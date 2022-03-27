package com.mnasat.nashmi.courier.domain.usecases.rewards

import base.shgardi.basestructure.data_layer.Resource
import base.shgardi.basestructure.data_layer.Status
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.repositries.FinanceRepository
import com.mnasat.nashmi.courier.presentation.models.rewards.*
import com.mnasat.nashmi.courier.presentation.reward.RewardStatues
import com.mnasat.nashmi.courier.presentation.reward.RewardTypes
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn

class GetCourierRewardProgressUseCase(
    private val repository: FinanceRepository,
    private val rewardPopupVisibilityUseCase: RewardPopupVisibilityUseCase
) {

    fun invoke(dispatcher: CoroutineDispatcher = Dispatchers.Default): Flow<Resource<CourierRewardItemUiState>> =
        flow {
            emit(Resource.loading())
            val result = repository.getCourierRewardProgress()
            emit(
                Resource(
                    status = Status.SUCCESS,
                    data = getUIStat().also {
                        if (it?.status == RewardStatues.IN_PROGRESS.value && it.policyTypeId == RewardTypes.WELCOME.value)
                            it.showNewRewardPopup =
                                rewardPopupVisibilityUseCase.invoke(it, dispatcher)
                        if (it?.status == RewardStatues.ACHIEVED.value)
                            it.showAchievedRewardPopup =
                                rewardPopupVisibilityUseCase.invoke(it, dispatcher)
                    },
                    message = result.getMessageError()
                )
            )
        }.flowOn(dispatcher)


    //// fake reward to test

    fun getUIStat(): CourierRewardItemUiState {
        val rewardSegmentUiState = RewardSegmentUiState(
            amount = "50.0",
            orderCount = 5,
            achievedOrderCount = 4,
            segmentProgress = 100,
            status = 1
        )

        val list = mutableListOf(rewardSegmentUiState, rewardSegmentUiState, rewardSegmentUiState, rewardSegmentUiState, rewardSegmentUiState, rewardSegmentUiState, rewardSegmentUiState, rewardSegmentUiState, rewardSegmentUiState, rewardSegmentUiState, rewardSegmentUiState, rewardSegmentUiState, rewardSegmentUiState)
        val courierRewardItemUiState = CourierRewardItemUiState(
            id = "98d6559b-357e-40f7-abd9-0459d93511cdabc",
            status = RewardStatues.ACHIEVED.value,
            rewardTitleText = R.string.daily_reward,
            rewardTitleDrawable = R.drawable.ic_daily_reward_title,
            rewardFormattedDate = "2022-03-09T03:00:00",
            amount = 15.0,
            achievedamount = 5.0,
            policyTypeId = 1,
            rewardsDate = "11/12/2022",
            driverRewardSegments = list
        )
        return courierRewardItemUiState
    }
}