package com.mnasat.nashmi.courier.presentation.odrd.provider.response

import com.shgardi.network.AppBaseResponse

data class FleetTokenResponse(
    val response: TokenResponse,
): AppBaseResponse() {

    override fun getError(): String? {
        return null
    }

    override fun getMessageError(): String? {
        return null
    }

    override fun getSuccess(): TokenResponse {
        return response
    }

    override fun isEmpty(): Boolean? {
        return null
    }

    override fun isError(): Boolean {
        return false
    }
}
