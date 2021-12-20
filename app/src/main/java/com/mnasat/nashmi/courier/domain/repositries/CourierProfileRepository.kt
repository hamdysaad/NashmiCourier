package com.mnasat.nashmi.courier.domain.repositries

import com.mnasat.nashmi.courier.domain.models.responses.UpdateDocumentResponse
import com.mnasat.nashmi.courier.domain.models.responses.WaitingCourierDocuments
import kotlinx.coroutines.Deferred
import okhttp3.MultipartBody

interface CourierProfileRepository {
    fun updateCourierDocuments(map: MultipartBody): Deferred<retrofit2.Response<UpdateDocumentResponse?>>

    fun getCourierDocuments(): Deferred<retrofit2.Response<WaitingCourierDocuments?>>
}