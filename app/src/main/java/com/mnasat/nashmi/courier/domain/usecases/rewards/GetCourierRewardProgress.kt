package com.mnasat.nashmi.courier.domain.usecases.rewards

import com.mnasat.nashmi.courier.domain.models.responses.CourierRewardItem
import com.mnasat.nashmi.courier.domain.models.responses.GetRewardProgressResponse
import com.mnasat.nashmi.courier.domain.models.responses.GetRewardsListResponse
import com.mnasat.nashmi.courier.domain.repositries.CourierProfileRepository
import kotlinx.coroutines.Deferred
import retrofit2.Response

class GetCourierRewardProgress(private val repository : CourierProfileRepository) {

    fun invoke() : Deferred<Response<GetRewardProgressResponse?>> {
      return   repository.getCourierRewardProgress()
    }



}