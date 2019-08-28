package com.mnasat.nashmi.repo.remote.retrofit.dto.checkSession

import com.mnasat.nashmi.courier.model.checkSession.Response

data class CheckSessionResponse(
        val message: String,
        val response: Response,
        val status: String
)