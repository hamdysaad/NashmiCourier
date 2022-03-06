package com.mnasat.nashmi.courier.data.repositries

import com.mnasat.nashmi.courier.data.apiservices.FinanceApiServices
import com.mnasat.nashmi.courier.data.datasource.localprefrences.FinanceLocalPreferencesDataSource
import com.mnasat.nashmi.courier.domain.models.responses.GetRewardProgressDto
import com.mnasat.nashmi.courier.domain.models.responses.GetRewardsListDto
import com.mnasat.nashmi.courier.domain.repositries.FinanceRepository

class FinanceDataRepository (val remoteApi : FinanceApiServices, private val preferenceData: FinanceLocalPreferencesDataSource) : FinanceRepository {

    override suspend fun getCourierRewards(): GetRewardsListDto {
        return  remoteApi.getCourierRewardsList()
    }

    override suspend fun getCourierRewardProgress(): GetRewardProgressDto {
        return  remoteApi.getCourierRewardProgress()
    }

    override suspend fun rewardPopupVisibility(rewardId: String): Boolean {
        return   preferenceData.isRewardPopupOpened(rewardId)
    }


}