package com.mnasat.nashmi.courier.domain.usecases.rewards

import com.mnasat.nashmi.courier.domain.repositries.FinanceRepository
import com.mnasat.nashmi.courier.presentation.models.rewards.RewardItemsUiState
import com.mnasat.nashmi.courier.presentation.models.rewards.fromRewardDto
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class GetCourierRewardsUseCase @Inject constructor(
    private val repository: FinanceRepository
) {

   suspend fun invoke(dispatcher: CoroutineDispatcher = Dispatchers.Default) = withContext(dispatcher){
       repository.getCourierRewards().map {
           RewardItemsUiState().fromRewardDto(it?.response).rewardsList
       }
   }


}
