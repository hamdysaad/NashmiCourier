package com.mnasat.nashmi.courier.model.appVersion

import com.mnasat.nashmi.courier.model.appVersion.Response

data class AppVersionResponse(
        val message: String,
        val response: Response,
        val status: String
)