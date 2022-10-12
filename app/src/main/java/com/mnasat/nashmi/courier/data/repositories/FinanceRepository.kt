package com.mnasat.nashmi.courier.data.repositories

import com.mnasat.nashmi.courier.data.finance.apiservices.FinanceApiServices
import com.mnasat.nashmi.courier.data.datasource.localprefrences.FinanceLocalPreferencesDataSource
import com.mnasat.nashmi.courier.domain.models.responses.GetRewardProgressDto
import com.mnasat.nashmi.courier.domain.models.responses.GetRewardsListDto
import com.mnasat.nashmi.courier.domain.repositries.FinanceRepository
import kotlinx.coroutines.flow.Flow


class FinanceDataRepository(
    val remoteApi: FinanceApiServices,
    private val preferenceData: FinanceLocalPreferencesDataSource
) : FinanceRepository {

    override suspend fun getCourierRewards(): GetRewardsListDto {
        return remoteApi.getCourierRewardsList()
    }

    override suspend fun getCourierRewardProgress(): GetRewardProgressDto {
        return remoteApi.getCourierRewardProgress()
    }

    override suspend fun retrieveSavedRewards(): Flow<Set<String>> {
        return  preferenceData.getStoredRewards()

    }

    override suspend fun savedRewards(rewards: Set<String>) {
         preferenceData.saveRewardId(rewards)
    }


}