package com.mnasat.nashmi.courier.domain.models.responses

import com.shgardi.network.AppBaseResponse


class GetWalletConfigurationResponse(
        val response: WalletConfigurationResponse
) : AppBaseResponse()

class WalletConfigurationResponse(
        val minimumAmount: String,
        val maximumAmount: String
)