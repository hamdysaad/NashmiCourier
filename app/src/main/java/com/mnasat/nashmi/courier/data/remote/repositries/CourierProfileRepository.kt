package com.mnasat.nashmi.courier.data.remote.repositries

import com.mnasat.nashmi.courier.data.remote.ApiServices
import com.mnasat.nashmi.courier.domain.models.responses.GetProfileResponse
import com.mnasat.nashmi.courier.domain.models.responses.ProfileResponse
import com.mnasat.nashmi.courier.domain.models.responses.UpdateDocumentResponse
import com.mnasat.nashmi.courier.domain.models.responses.WaitingCourierDocuments
import com.mnasat.nashmi.courier.domain.repositries.CourierProfileRepository
import kotlinx.coroutines.Deferred
import okhttp3.MultipartBody
import retrofit2.Response


class CourierProfileDataRepository(val apiService: ApiServices) : CourierProfileRepository {

    override fun updateCourierDocuments(map: MultipartBody): Deferred<Response<UpdateDocumentResponse?>> {
        return apiService.updateCourierDocumentsAsync(map)
    }

    override fun getCourierDocuments(): Deferred<Response<UpdateDocumentResponse?>> {
        return apiService.getCourierDocumentsAsync()
    }

    override fun getUserProfile(): Deferred<Response<GetProfileResponse?>> {
        return apiService.getProfileAsync()
    }

}
