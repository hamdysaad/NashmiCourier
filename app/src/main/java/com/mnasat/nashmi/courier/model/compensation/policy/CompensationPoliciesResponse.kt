package com.mnasat.nashmi.courier.model.compensation.policy

data class CompensationPoliciesResponse(
    val message: String,
    val response: List<Response>,
    val status: String
)