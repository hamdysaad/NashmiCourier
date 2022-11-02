package com.mnasat.nashmi.courier.domain.usecases.courierprofile

import com.mnasat.nashmi.courier.domain.models.responses.UpdateDocumentResponse
import com.mnasat.nashmi.courier.domain.repositries.CourierProfileRepository
import kotlinx.coroutines.Deferred
import okhttp3.MultipartBody
import retrofit2.Response
import javax.inject.Inject

class UpdateProfileDocuments  @Inject constructor(private val repo: CourierProfileRepository) {

    operator fun invoke(map: MultipartBody): Deferred<Response<UpdateDocumentResponse?>> {
        return repo.updateCourierDocuments(map)
    }

    fun getWaitingCourierDocuments(): Deferred<Response<UpdateDocumentResponse?>> {
        return repo.getCourierDocuments()
    }

}