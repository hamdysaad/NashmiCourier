package com.mnasat.nashmi.courier.domain.models.compensation.questions

data class GetCompensationQuestionsResponse(
    val message: String,
    val compensationQuestionsResponse: List<CompensationQuestionsResponse>,
    val status: String
)