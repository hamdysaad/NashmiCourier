package com.mnasat.nashmi.courier.domain.usecases.rewards

import base.shgardi.basestructure.base.authentication.ProfilePref
import base.shgardi.basestructure.utils.Timber
import com.mnasat.nashmi.courier.domain.repositries.FinanceRepository
import com.mnasat.nashmi.courier.presentation.models.rewards.CourierRewardItemUiState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking

class RewardPopupVisibilityUseCase(
    private val financeRepository: FinanceRepository,
    val profile: ProfilePref
) {

    var phone =""
    init {
         phone = profile.getUserInfo().id?:""
    }
   suspend fun invoke(reward: CourierRewardItemUiState?,dispatcher: CoroutineDispatcher = Dispatchers.Default): Boolean {

        val rewardId = phone.plus(reward?.id).plus(reward?.status)
       Timber.d("rewardId is $reward")
       Timber.d("userId is $phone")
        val existingRewards =
            runBlocking(dispatcher) { financeRepository.retrieveSavedRewards().first() }.toMutableSet()
       Timber.d("rewardlist  is $existingRewards")
       Timber.d("isExists  ${existingRewards.contains(rewardId)}")

       return if (existingRewards.contains(rewardId))
            false
        else {
             existingRewards.add(rewardId)
            runBlocking(dispatcher) {financeRepository.savedRewards(existingRewards) }
            true
        }
    }

}