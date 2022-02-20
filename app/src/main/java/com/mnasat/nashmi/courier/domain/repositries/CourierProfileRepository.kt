package com.mnasat.nashmi.courier.domain.repositries

import com.mnasat.nashmi.courier.domain.models.responses.*
import kotlinx.coroutines.Deferred
import okhttp3.MultipartBody

interface CourierProfileRepository {
    fun updateCourierDocuments(map: MultipartBody): Deferred<retrofit2.Response<UpdateDocumentResponse?>>

    fun getCourierDocuments(): Deferred<retrofit2.Response<UpdateDocumentResponse?>>

    fun getUserProfile() : Deferred<retrofit2.Response<GetProfileResponse?>>

    fun getCourierRewards() : Deferred<retrofit2.Response<GetRewardsListResponse?>>

    fun getCourierRewardProgress() : Deferred<retrofit2.Response<GetRewardProgressResponse?>>
}