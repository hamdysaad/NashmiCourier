package com.mnasat.nashmi.courier.domain.usecases.rewards

import com.mnasat.nashmi.courier.domain.models.responses.GetRewardsListResponse
import com.mnasat.nashmi.courier.domain.repositries.CourierProfileRepository
import kotlinx.coroutines.Deferred
import retrofit2.Response

class GetCourierRewards(private val repository : CourierProfileRepository) {

    fun invoke() : Deferred<Response<GetRewardsListResponse?>> {
      return   repository.getCourierRewards()
    }



}