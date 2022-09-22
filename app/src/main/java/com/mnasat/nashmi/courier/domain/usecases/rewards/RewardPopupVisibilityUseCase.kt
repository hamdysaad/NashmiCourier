package com.mnasat.nashmi.courier.domain.usecases.rewards

import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.utils.Timber
import com.mnasat.nashmi.courier.domain.models.responses.CourierRewardItemDto
import com.mnasat.nashmi.courier.domain.repositries.FinanceRepository
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class RewardPopupVisibilityUseCase  @Inject constructor(
    private val financeRepository: FinanceRepository,
    val profile: ProfilePref
) {

    var phone = ""

    suspend fun invoke(
        reward: CourierRewardItemDto?,
        dispatcher: CoroutineDispatcher = Dispatchers.Default
    ): Boolean {

        phone = profile.getUserInfo().phoneNumber ?: ""
        val rewardId = phone.plus(reward?.id).plus(reward?.status)
        Timber.d("rewardId is $rewardId")
        Timber.d("userId is $phone")

        val existingRewards = withContext(CoroutineScope(dispatcher).coroutineContext) {
            financeRepository.retrieveSavedRewards().first()
        }.toMutableSet()

        return if (existingRewards.contains(rewardId))
        {
            Timber.d("reward exists false")
            false
        }

        else {
            existingRewards.add(rewardId)
            withContext(CoroutineScope(dispatcher).coroutineContext){
                financeRepository.savedRewards(existingRewards)
            }
            Timber.d("reward exists true")
            Timber.d("rewardlist2  is $existingRewards")
            true
        }
    }
}


//        Timber.d("rewardlist  is $existingRewards")
//        Timber.d("isExists  ${existingRewards.contains(rewardId)}")
//
//


