package com.mnasat.nashmi.courier.domain.repositries

import com.mnasat.nashmi.courier.domain.models.responses.GetRewardProgressDto
import com.mnasat.nashmi.courier.domain.models.responses.GetRewardsListDto
import kotlinx.coroutines.flow.Flow

interface FinanceRepository {

    suspend fun getCourierRewards(): GetRewardsListDto

    suspend fun getCourierRewardProgress(): GetRewardProgressDto

    suspend fun retrieveSavedRewards(): Flow<Set<String>>

    suspend fun savedRewards(rewards : Set<String>)

}