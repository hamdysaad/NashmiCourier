package com.mnasat.nashmi.courier.domain.usecases.rewards

import base.shgardi.basestructure.base.authentication.ProfilePref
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
         phone = profile.getUserInfo().phoneNumber?:""
    }
    fun invoke(reward: CourierRewardItemUiState?,dispatcher: CoroutineDispatcher = Dispatchers.Default): Boolean {

        val rewardId = phone.plus(reward?.id).plus(reward?.status)
        val existingRewards =
            runBlocking(dispatcher) { financeRepository.retrieveSavedRewards().first() }.toMutableSet()
        return if (existingRewards.contains(rewardId))
            false
        else {
             existingRewards.add(rewardId)
            runBlocking(dispatcher) {financeRepository.savedRewards(existingRewards) }
            true
        }
    }

}