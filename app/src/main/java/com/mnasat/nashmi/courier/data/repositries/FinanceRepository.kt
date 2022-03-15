package com.mnasat.nashmi.courier.data.repositries

import base.shgardi.basestructure.utils.Timber
import com.mnasat.nashmi.courier.data.apiservices.FinanceApiServices
import com.mnasat.nashmi.courier.data.datasource.localprefrences.FinanceLocalPreferencesDataSource
import com.mnasat.nashmi.courier.domain.models.responses.GetRewardProgressDto
import com.mnasat.nashmi.courier.domain.models.responses.GetRewardsListDto
import com.mnasat.nashmi.courier.domain.repositries.FinanceRepository
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.launch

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