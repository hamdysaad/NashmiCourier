package com.mnasat.nashmi.courier.domain.models.responses

import com.shgardi.network.AppBaseResponse

data class UpdateDocumentResponse(
    val response: RequestUpdateDocumentResponse
) : AppBaseResponse()

class RequestUpdateDocumentResponse(
    val isComplete: Boolean, val images: List<Image>
)

data class Image(
    val currentUrl: String,
    val id: String,
    val imageType: Int,
    val rejectReason: RejectReason,
    val status: Int,
    val url: String
)

data class RejectReason(
    val ar: String, val en: String
)