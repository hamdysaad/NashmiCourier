package com.mnasat.nashmi.courier.data.remote.repositries

import com.mnasat.nashmi.courier.data.remote.ApiServices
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

    override fun getCourierDocuments(): Deferred<Response<WaitingCourierDocuments?>> {
        return apiService.getCourierDocumentsAsync()
    }

}
