package com.mnasat.nashmi.courier.domain.repositries

import com.mnasat.nashmi.courier.domain.models.responses.*
import kotlinx.coroutines.Deferred
import okhttp3.MultipartBody

interface FinanceRepository {

    fun getCourierRewards() : Deferred<retrofit2.Response<GetRewardsListResponse?>>

    fun getCourierRewardProgress() : Deferred<retrofit2.Response<GetRewardProgressResponse?>>
}