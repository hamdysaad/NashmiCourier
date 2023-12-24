package com.mnasat.nashmi.courier.data.repositories


import com.mnasat.nashmi.courier.data.datasource.localprefrences.FinanceLocalPreferencesDataSource
import com.mnasat.nashmi.courier.data.datasource.remote.FinanceRemoteDataSource
import com.mnasat.nashmi.courier.domain.models.responses.GetRewardProgressDto
import com.mnasat.nashmi.courier.domain.models.responses.GetRewardsListDto
import com.mnasat.nashmi.courier.domain.repositries.FinanceRepository
import com.shgardi.network.NetworkResource
import kotlinx.coroutines.flow.Flow


class FinanceDataRepository(
    private val dataSource: FinanceRemoteDataSource,
    private val preferenceData: FinanceLocalPreferencesDataSource
) : FinanceRepository {

    override suspend fun getCourierRewards(): NetworkResource<GetRewardsListDto?> {
        return dataSource.getRewardsList()
    }

    override suspend fun getCourierRewardProgress(): NetworkResource<GetRewardProgressDto?> {
        return dataSource.getRewardsProgress()
    }

    override suspend fun retrieveSavedRewards(): Flow<Set<String>> {
        return  preferenceData.getStoredRewards()

    }

    override suspend fun savedRewards(rewards: Set<String>) {
         preferenceData.saveRewardId(rewards)
    }


}