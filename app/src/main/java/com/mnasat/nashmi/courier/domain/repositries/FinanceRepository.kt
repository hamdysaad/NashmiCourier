package com.mnasat.nashmi.courier.domain.repositries

import com.mnasat.nashmi.courier.domain.models.responses.GetRewardProgressDto
import com.mnasat.nashmi.courier.domain.models.responses.GetRewardsListDto

interface FinanceRepository {

    suspend fun getCourierRewards(): GetRewardsListDto

    suspend fun getCourierRewardProgress(): GetRewardProgressDto

    suspend fun rewardPopupVisibility(rewardId :String): Boolean

}