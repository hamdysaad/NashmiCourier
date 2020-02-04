package com.mnasat.nashmi.courier.model.compensation.questions

data class GetCompensationQuestionsResponse(
    val message: String,
    val response: List<Response>,
    val status: String
)