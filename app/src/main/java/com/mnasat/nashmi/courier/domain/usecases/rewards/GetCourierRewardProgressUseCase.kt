package com.mnasat.nashmi.courier.domain.usecases.rewards

import com.shgardi.network.NetworkResource
import com.shgardi.network.Status
import com.mnasat.nashmi.courier.R
import com.mnasat.nashmi.courier.domain.repositries.FinanceRepository
import com.mnasat.nashmi.courier.presentation.models.rewards.*
import com.mnasat.nashmi.courier.presentation.reward.RewardStatues
import com.mnasat.nashmi.courier.presentation.reward.RewardTypes
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class GetCourierRewardProgressUseCase  @Inject constructor(
    private val repository: FinanceRepository,
    private val rewardPopupVisibilityUseCase: RewardPopupVisibilityUseCase
) {

    fun invoke(dispatcher: CoroutineDispatcher = Dispatchers.Default): Flow<NetworkResource<CourierRewardItemUiState>> =
        flow {
            emit(NetworkResource.loading())
            val result = repository.getCourierRewardProgress()
            emit(
                NetworkResource(
                    status = Status.SUCCESS,
                    data = result.response?.mapToRewardUiState().also {
                        if (it?.status == RewardStatues.IN_PROGRESS.value && it.policyTypeId == RewardTypes.WELCOME.value)
                            it.showNewRewardPopup =
                                rewardPopupVisibilityUseCase.invoke(result.response, dispatcher)
                        if (it?.status == RewardStatues.ACHIEVED.value)
                            it.showAchievedRewardPopup =
                                rewardPopupVisibilityUseCase.invoke(result.response, dispatcher)
                        else if (result.response?.welcomedRewardStatus == RewardStatues.ACHIEVED.value)
                            it?.showAchievedRewardPopup = rewardPopupVisibilityUseCase.invoke(result.response.also { dto->
                                dto.id = result.response.welcomedRewardId
                                dto.status = RewardStatues.ACHIEVED.value
                            }, dispatcher)
                    },
                    message = result.getMessageError()
                )
            )
        }.catch {
            emit(NetworkResource.error(null))
        }.flowOn(dispatcher)


    //// fake reward to test
    fun getUIStat(): CourierRewardItemUiState = CourierRewardItemUiState(
        id = "98d6559b-357e-40f7-abd9-0459d93511cdabc",
        status = RewardStatues.ACHIEVED.value,
        rewardTitleText = R.string.daily_reward,
        rewardTitleDrawable = R.drawable.ic_daily_reward_title,
        rewardFormattedDate = "2022-03-09T03:00:00",
        amount = 15.0,
        achievedamount = 5.0,
        policyTypeId = 1,
        rewardsDate = "11/12/2022"
    )
}